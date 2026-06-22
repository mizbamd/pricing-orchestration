package io.reference.pricing.pricing.rules;

import io.reference.pricing.pricing.domain.PriceChangeProposal;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Optional;

/** Pricing materially above a known competitor price is a SOFT violation (needs sign-off). */
@Component
public class CompetitiveRule implements PricingRule {

    private static final BigDecimal TOLERANCE = BigDecimal.valueOf(1.10); // 10% above competitor

    @Override
    public Optional<RuleViolation> evaluate(PriceChangeProposal proposal) {
        BigDecimal competitor = proposal.getCompetitorPrice();
        if (competitor == null || competitor.signum() == 0) {
            return Optional.empty();
        }
        BigDecimal threshold = competitor.multiply(TOLERANCE);
        if (proposal.getProposedPrice().compareTo(threshold) > 0) {
            return Optional.of(new RuleViolation(
                    "COMPETITIVE",
                    "proposed " + proposal.getProposedPrice() + " exceeds competitor " + competitor + " +10%",
                    RuleViolation.Severity.SOFT));
        }
        return Optional.empty();
    }
}
