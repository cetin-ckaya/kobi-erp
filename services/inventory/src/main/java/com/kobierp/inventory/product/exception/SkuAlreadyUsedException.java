package com.kobierp.inventory.product.exception;

public class SkuAlreadyUsedException extends RuntimeException {
    public SkuAlreadyUsedException(String sku) {
        super("SKU already exists: " + sku);
    }
}
