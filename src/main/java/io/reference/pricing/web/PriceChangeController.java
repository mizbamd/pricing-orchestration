package io.reference.pricing.web;

import io.reference.pricing.approval.PriceApprovalWorkflow;
import io.reference.pricing.pricing.domain.PriceChangeProposal;
import io.reference.pricing.pricing.domain.ProposalRepository;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

/** API-first surface (the "A" in MACH). Headless: no UI, just JSON over HTTP. */
@RestController
@RequestMapping("/api/price-changes")
public class PriceChangeController {

    private final PriceApprovalWorkflow workflow;
    private final ProposalRepository proposals;

    public PriceChangeController(PriceApprovalWorkflow workflow, ProposalRepository proposals) {
        this.workflow = workflow;
        this.proposals = proposals;
    }

    public record CreateProposal(
            @NotNull String sku,
            @NotNull @Positive BigDecimal currentPrice,
            @NotNull @Positive BigDecimal proposedPrice,
            @NotNull @Positive BigDecimal unitCost,
            BigDecimal competitorPrice) {
    }

    @PostMapping
    public ResponseEntity<PriceChangeProposal> create(@RequestBody CreateProposal req) {
        PriceChangeProposal proposal = new PriceChangeProposal(
                "pcp-" + UUID.randomUUID(), req.sku(), req.currentPrice(),
                req.proposedPrice(), req.unitCost(), req.competitorPrice());
        return ResponseEntity.status(HttpStatus.CREATED).body(workflow.submit(proposal));
    }

    @PostMapping("/{id}/approve")
    public PriceChangeProposal approve(@PathVariable String id,
                                       @RequestParam(defaultValue = "manager") String approver) {
        return workflow.approve(id, approver);
    }

    @PostMapping("/{id}/reject")
    public PriceChangeProposal reject(@PathVariable String id,
                                      @RequestParam(defaultValue = "manager") String approver) {
        return workflow.reject(id, approver);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PriceChangeProposal> get(@PathVariable String id) {
        return proposals.findById(id).map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @ExceptionHandler({IllegalArgumentException.class, IllegalStateException.class})
    public ResponseEntity<Map<String, String>> handle(RuntimeException e) {
        return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
    }
}
