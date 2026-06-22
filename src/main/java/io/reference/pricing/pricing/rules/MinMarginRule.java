package io.reference.pricing.pricing.rules;

import io.reference.pricing.pricing.domain.PriceChangeProposal;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Optional;

/** Proposed price must keep gross margin at or above a floor. Below floor is a HARD violation. */
@Component
public class MinMarginRule implements PricingRule {

    private static final BigDecimal MIN_MARGIN_PCT = BigDecimal.valueOf(5);

    @Override
    public Optional<RuleViolation> evaluate(PriceChangeProposal proposal) {
        if (proposal.marginPct().compareTo(MIN_MARGIN_PCT) < 0) {
            return Optional.of(new RuleViolation(
                    "MIN_MARGIN",
                    "margin " + proposal.marginPct() + "% below floor " + MIN_MARGIN_PCT + "%",
                    RuleViolation.Severity.HARD));
        }
        return Optional.empty();
    }
}
