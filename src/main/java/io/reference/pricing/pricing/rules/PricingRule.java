package io.reference.pricing.pricing.rules;

import io.reference.pricing.pricing.domain.PriceChangeProposal;

import java.util.Optional;

/** A single governance rule. Returns a violation if the proposal breaks it. */
public interface PricingRule {

    Optional<RuleViolation> evaluate(PriceChangeProposal proposal);
}
