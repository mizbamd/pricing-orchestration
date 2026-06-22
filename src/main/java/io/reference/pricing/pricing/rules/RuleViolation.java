package io.reference.pricing.pricing.rules;

/** A rule violation with a severity that influences the approval decision. */
public record RuleViolation(String rule, String message, Severity severity) {

    public enum Severity {
        /** Must be blocked outright. */
        HARD,
        /** Allowed only with human approval. */
        SOFT
    }
}
