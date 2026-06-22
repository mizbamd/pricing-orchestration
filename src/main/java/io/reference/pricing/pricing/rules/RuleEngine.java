package io.reference.pricing.pricing.rules;

import io.reference.pricing.pricing.domain.PriceChangeProposal;
import org.springframework.stereotype.Component;

import java.util.List;

/** Evaluates all registered rules. Spring injects every PricingRule bean, so adding a rule is a
 * matter of dropping in a new @Component -- open/closed. */
@Component
public class RuleEngine {

    private final List<PricingRule> rules;

    public RuleEngine(List<PricingRule> rules) {
        this.rules = rules;
    }

    public record Outcome(List<RuleViolation> violations) {
        public boolean hasHardViolation() {
            return violations.stream().anyMatch(v -> v.severity() == RuleViolation.Severity.HARD);
        }

        public boolean requiresApproval() {
            return violations.stream().anyMatch(v -> v.severity() == RuleViolation.Severity.SOFT);
        }

        public String summary() {
            return violations.stream()
                    .map(v -> v.rule() + ":" + v.message())
                    .reduce((a, b) -> a + "; " + b)
                    .orElse("");
        }
    }

    public Outcome evaluate(PriceChangeProposal proposal) {
        List<RuleViolation> violations = rules.stream()
                .map(rule -> rule.evaluate(proposal))
                .filter(java.util.Optional::isPresent)
                .map(java.util.Optional::get)
                .toList();
        return new Outcome(violations);
    }
}
