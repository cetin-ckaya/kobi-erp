package com.kobierp.inventory.product.dto;

import com.kobierp.inventory.product.entity.Product;

import java.math.BigDecimal;
import java.util.UUID;

public record ProductResponse(
        UUID id,
        String sku,
        String name,
        String unit,
        BigDecimal minStock
) {
    public static ProductResponse from(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getSku(),
                product.getName(),
                product.getUnit(),
                product.getMinStock()
        );
    }
}
