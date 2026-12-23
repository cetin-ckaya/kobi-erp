package com.kobierp.inventory.product.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "products")
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "tenant_id", nullable = false, updatable = false)
    private UUID tenantId;

    @Column(name = "sku", nullable = false)
    private String sku;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "unit", nullable = false)
    private String unit;

    // Kilogram gibi birimler için ondalıklı
    @Column(name = "min_stock", nullable = false, precision = 15, scale = 3)
    private BigDecimal minStock;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected Product() {}

    public Product(UUID tenantId, String sku, String name, String unit, BigDecimal minStock) {
        this.tenantId = tenantId;
        this.sku = sku;
        this.name = name;
        this.unit = unit;
        this.minStock = minStock;
    }

    public UUID getId() {
        return id;
    }

    public UUID getTenantId() {
        return tenantId;
    }

    public String getSku() {
        return sku;
    }

    public String getName() {
        return name;
    }

    public String getUnit() {
        return unit;
    }

    public BigDecimal getMinStock() {
        return minStock;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
