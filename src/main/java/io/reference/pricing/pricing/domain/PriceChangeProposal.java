package io.reference.pricing.pricing.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Aggregate root for the Pricing bounded context. Encapsulates the invariants of a proposed price
 * change and its lifecycle transitions; status changes go through methods, never raw setters.
 */
@Entity
@Table(name = "price_change_proposal")
public class PriceChangeProposal {

    @Id
    @Column(length = 64)
    private String id;

    @Column(nullable = false, length = 64)
    private String sku;

    @Column(name = "current_price", nullable = false, precision = 19, scale = 4)
    private BigDecimal currentPrice;

    @Column(name = "proposed_price", nullable = false, precision = 19, scale = 4)
    private BigDecimal proposedPrice;

    @Column(name = "unit_cost", nullable = false, precision = 19, scale = 4)
    private BigDecimal unitCost;

    @Column(name = "competitor_price", precision = 19, scale = 4)
    private BigDecimal competitorPrice;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private ProposalStatus status = ProposalStatus.DRAFT;

    @Column(name = "violations", length = 1024)
    private String violations = "";

    @Column(name = "decided_by")
    private String decidedBy;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    protected PriceChangeProposal() {
    }

    public PriceChangeProposal(String id, String sku, BigDecimal currentPrice, BigDecimal proposedPrice,
                               BigDecimal unitCost, BigDecimal competitorPrice) {
        this.id = id;
        this.sku = sku;
        this.currentPrice = currentPrice;
        this.proposedPrice = proposedPrice;
        this.unitCost = unitCost;
        this.competitorPrice = competitorPrice;
    }

    public void recordViolations(String violations) {
        this.violations = violations;
    }

    public void markPendingApproval(String violations) {
        this.status = ProposalStatus.PENDING_APPROVAL;
        this.violations = violations;
    }

    public void approve(String approver) {
        if (status != ProposalStatus.PENDING_APPROVAL && status != ProposalStatus.DRAFT) {
            throw new IllegalStateException("cannot approve from " + status);
        }
        this.status = ProposalStatus.APPROVED;
        this.decidedBy = approver;
    }

    public void reject(String approver) {
        this.status = ProposalStatus.REJECTED;
        this.decidedBy = approver;
    }

    public void publish() {
        if (status != ProposalStatus.APPROVED) {
            throw new IllegalStateException("cannot publish from " + status);
        }
        this.status = ProposalStatus.PUBLISHED;
    }

    public void rollBack() {
        this.status = ProposalStatus.ROLLED_BACK;
    }

    public BigDecimal marginPct() {
        if (proposedPrice.signum() == 0) {
            return BigDecimal.ZERO;
        }
        return proposedPrice.subtract(unitCost)
                .divide(proposedPrice, 6, java.math.RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100));
    }

    public BigDecimal increasePct() {
        if (currentPrice.signum() == 0) {
            return BigDecimal.ZERO;
        }
        return proposedPrice.subtract(currentPrice)
                .divide(currentPrice, 6, java.math.RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100));
    }

    public String getId() {
        return id;
    }

    public String getSku() {
        return sku;
    }

    public BigDecimal getCurrentPrice() {
        return currentPrice;
    }

    public BigDecimal getProposedPrice() {
        return proposedPrice;
    }

    public BigDecimal getUnitCost() {
        return unitCost;
    }

    public BigDecimal getCompetitorPrice() {
        return competitorPrice;
    }

    public ProposalStatus getStatus() {
        return status;
    }

    public String getViolations() {
        return violations;
    }

    public String getDecidedBy() {
        return decidedBy;
    }
}
