package io.reference.pricing.approval;

import io.reference.pricing.events.PricingEvents.PriceChangePublished;
import io.reference.pricing.events.PricingEvents.PriceChangeRollbackRequested;
import io.reference.pricing.pricing.domain.PriceChangeProposal;
import io.reference.pricing.pricing.domain.ProposalRepository;
import io.reference.pricing.pricing.rules.RuleEngine;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * ORCHESTRATION: an explicit state machine driving the price-change lifecycle. This is the role a
 * Camunda BPMN process or a Temporal workflow plays in production -- a single place that owns the
 * sequence of steps and decisions:
 *
 *   submit -> evaluate rules -> [auto-approve | pending-approval | reject]
 *   approve -> publish (emits an event that kicks off the choreography in other contexts)
 *
 * The post-publish cross-context work is choreography (see CatalogChoreographyHandlers); the
 * compensation path lands back here via onRollbackRequested.
 */
@Service
public class PriceApprovalWorkflow {

    private final ProposalRepository proposals;
    private final RuleEngine ruleEngine;
    private final ApplicationEventPublisher events;

    public PriceApprovalWorkflow(ProposalRepository proposals, RuleEngine ruleEngine,
                                 ApplicationEventPublisher events) {
        this.proposals = proposals;
        this.ruleEngine = ruleEngine;
        this.events = events;
    }

    @Transactional
    public PriceChangeProposal submit(PriceChangeProposal proposal) {
        RuleEngine.Outcome outcome = ruleEngine.evaluate(proposal);

        if (outcome.hasHardViolation()) {
            proposal.recordViolations(outcome.summary());
            proposal.reject("system:rules");
            return proposals.save(proposal);
        }

        if (outcome.requiresApproval()) {
            proposal.markPendingApproval(outcome.summary());
            return proposals.save(proposal);
        }

        // Clean: auto-approve and publish.
        proposal.approve("system:auto");
        proposals.save(proposal);
        return publish(proposal);
    }

    @Transactional
    public PriceChangeProposal approve(String proposalId, String approver) {
        PriceChangeProposal proposal = load(proposalId);
        proposal.approve(approver);
        proposals.save(proposal);
        return publish(proposal);
    }

    @Transactional
    public PriceChangeProposal reject(String proposalId, String approver) {
        PriceChangeProposal proposal = load(proposalId);
        proposal.reject(approver);
        return proposals.save(proposal);
    }

    private PriceChangeProposal publish(PriceChangeProposal proposal) {
        proposal.publish();
        proposals.save(proposal);
        // Emitting this event starts the choreography. A failing handler may compensate (rollback)
        // by writing ROLLED_BACK, so we must re-read the authoritative state rather than re-saving
        // the now-stale local object.
        events.publishEvent(new PriceChangePublished(
                proposal.getId(), proposal.getSku(), proposal.getProposedPrice()));
        return proposals.findById(proposal.getId()).orElseThrow();
    }

    /** Compensation endpoint of the choreography saga: revert a published proposal. */
    @EventListener
    @Transactional
    public void onRollbackRequested(PriceChangeRollbackRequested event) {
        PriceChangeProposal proposal = load(event.proposalId());
        proposal.rollBack();
        proposals.save(proposal);
    }

    private PriceChangeProposal load(String proposalId) {
        return proposals.findById(proposalId)
                .orElseThrow(() -> new IllegalArgumentException("unknown proposal " + proposalId));
    }
}
