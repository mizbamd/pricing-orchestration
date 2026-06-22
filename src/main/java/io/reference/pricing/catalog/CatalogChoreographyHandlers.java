package io.reference.pricing.catalog;

import io.reference.pricing.events.PricingEvents.CatalogUpdated;
import io.reference.pricing.events.PricingEvents.PriceChangePublished;
import io.reference.pricing.events.PricingEvents.PriceChangeRollbackRequested;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * CHOREOGRAPHY participants. Each reacts to events independently -- there is no orchestrator telling
 * them what to do. If the catalog update fails, this context emits a compensation request rather
 * than throwing across a transaction boundary, and the pricing context rolls the proposal back.
 */
@Component
public class CatalogChoreographyHandlers {

    private static final Logger log = LoggerFactory.getLogger(CatalogChoreographyHandlers.class);

    /** SKUs containing this marker simulate a downstream failure to demonstrate compensation. */
    static final String FAILING_SKU_MARKER = "FAIL";

    private final CatalogRepository catalog;
    private final ApplicationEventPublisher events;

    public CatalogChoreographyHandlers(CatalogRepository catalog, ApplicationEventPublisher events) {
        this.catalog = catalog;
        this.events = events;
    }

    @EventListener
    public void onPriceChangePublished(PriceChangePublished event) {
        if (event.sku().contains(FAILING_SKU_MARKER)) {
            log.warn("Catalog update failed for {} -- requesting compensation", event.sku());
            events.publishEvent(new PriceChangeRollbackRequested(
                    event.proposalId(), event.sku(), "catalog update failed"));
            return;
        }
        CatalogEntry entry = catalog.findById(event.sku())
                .orElseGet(() -> new CatalogEntry(event.sku(), event.newPrice()));
        entry.updatePrice(event.newPrice());
        catalog.save(entry);
        log.info("Catalog updated for {} -> {}", event.sku(), event.newPrice());
        events.publishEvent(new CatalogUpdated(event.proposalId(), event.sku()));
    }

    @EventListener
    public void onCatalogUpdated(CatalogUpdated event) {
        // Search/index context reacts independently (here just logged).
        log.info("Search index refreshed for {}", event.sku());
    }
}
