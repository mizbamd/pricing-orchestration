package io.reference.pricing.pricing.rules;

import io.reference.pricing.pricing.domain.PriceChangeProposal;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Optional;

/** A large single-step price increase is a SOFT violation: allowed only with human approval. */
@Component
public class MaxIncreaseRule implements PricingRule {

    private static final BigDecimal MAX_INCREASE_PCT = BigDecimal.valueOf(20);

    @Override
    public Optional<RuleViolation> evaluate(PriceChangeProposal proposal) {
        if (proposal.increasePct().compareTo(MAX_INCREASE_PCT) > 0) {
            return Optional.of(new RuleViolation(
                    "MAX_INCREASE",
                    "increase " + proposal.increasePct() + "% exceeds " + MAX_INCREASE_PCT + "%",
                    RuleViolation.Severity.SOFT));
        }
        return Optional.empty();
    }
}
