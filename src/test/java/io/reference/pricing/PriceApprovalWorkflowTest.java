package io.reference.pricing;

import io.reference.pricing.approval.PriceApprovalWorkflow;
import io.reference.pricing.catalog.CatalogRepository;
import io.reference.pricing.pricing.domain.PriceChangeProposal;
import io.reference.pricing.pricing.domain.ProposalStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class PriceApprovalWorkflowTest {

    @Autowired
    PriceApprovalWorkflow workflow;

    @Autowired
    CatalogRepository catalog;

    private PriceChangeProposal proposal(String sku, String current, String proposed, String cost, String competitor) {
        return new PriceChangeProposal(
                "pcp-" + sku + "-" + System.nanoTime(), sku,
                new BigDecimal(current), new BigDecimal(proposed), new BigDecimal(cost),
                competitor == null ? null : new BigDecimal(competitor));
    }

    @Test
    void cleanProposalAutoApprovesPublishesAndUpdatesCatalogViaChoreography() {
        PriceChangeProposal result = workflow.submit(
                proposal("SKU-OK", "10.00", "11.00", "5.00", "10.50"));

        assertThat(result.getStatus()).isEqualTo(ProposalStatus.PUBLISHED);
        assertThat(catalog.findById("SKU-OK")).isPresent();
        assertThat(catalog.findById("SKU-OK").get().getPrice()).isEqualByComparingTo("11.00");
    }

    @Test
    void belowMinMarginIsHardRejected() {
        PriceChangeProposal result = workflow.submit(
                proposal("SKU-THIN", "10.00", "5.10", "5.00", null));

        assertThat(result.getStatus()).isEqualTo(ProposalStatus.REJECTED);
        assertThat(result.getViolations()).contains("MIN_MARGIN");
    }

    @Test
    void largeIncreaseRequiresHumanApprovalThenPublishes() {
        PriceChangeProposal pending = workflow.submit(
                proposal("SKU-JUMP", "10.00", "13.00", "4.00", null));
        assertThat(pending.getStatus()).isEqualTo(ProposalStatus.PENDING_APPROVAL);
        assertThat(pending.getViolations()).contains("MAX_INCREASE");

        PriceChangeProposal approved = workflow.approve(pending.getId(), "merch-manager");
        assertThat(approved.getStatus()).isEqualTo(ProposalStatus.PUBLISHED);
    }

    @Test
    void downstreamFailureTriggersChoreographedCompensationRollback() {
        // SKU contains FAIL => catalog handler emits a rollback request (compensation).
        PriceChangeProposal result = workflow.submit(
                proposal("SKU-FAIL", "10.00", "11.00", "5.00", null));

        assertThat(result.getStatus()).isEqualTo(ProposalStatus.ROLLED_BACK);
    }
}
