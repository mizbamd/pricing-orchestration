package io.reference.pricing.pricing.domain;

/** Lifecycle of a price change. Transitions are driven by the approval workflow (orchestration). */
public enum ProposalStatus {
    DRAFT,
    PENDING_APPROVAL,
    APPROVED,
    REJECTED,
    PUBLISHED,
    ROLLED_BACK
}
