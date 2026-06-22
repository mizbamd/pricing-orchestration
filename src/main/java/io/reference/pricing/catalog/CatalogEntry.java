package io.reference.pricing.catalog;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;

/** Read model owned by the Catalog bounded context, updated reactively after a price publishes. */
@Entity
@Table(name = "catalog_entry")
public class CatalogEntry {

    @Id
    @Column(length = 64)
    private String sku;

    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal price;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    protected CatalogEntry() {
    }

    public CatalogEntry(String sku, BigDecimal price) {
        this.sku = sku;
        this.price = price;
    }

    public void updatePrice(BigDecimal price) {
        this.price = price;
        this.updatedAt = Instant.now();
    }

    public String getSku() {
        return sku;
    }

    public BigDecimal getPrice() {
        return price;
    }
}
