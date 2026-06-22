package io.reference.pricing.events;

import java.math.BigDecimal;

/**
 * Domain events used for CHOREOGRAPHY across bounded contexts. Here they travel on Spring's
 * in-process event bus for a dependency-free demo; in production they are published to Kafka and
 * each context subscribes independently (no central coordinator) -- that is what makes it
 * choreography rather than orchestration.
 */
public final class PricingEvents {

    private PricingEvents() {
    }

    public record PriceChangePublished(String proposalId, String sku, BigDecimal newPrice) {
    }

    public record CatalogUpdated(String proposalId, String sku) {
    }

    public record PriceChangeRollbackRequested(String proposalId, String sku, String reason) {
    }
}
