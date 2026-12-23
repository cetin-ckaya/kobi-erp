package com.kobierp.inventory.product.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

// tenantId burada bilerek yok: istemciden değil, token'dan alınır.
public record CreateProductRequest(
        @NotBlank
        @Size(max = 64)
        String sku,

        @NotBlank
        @Size(max = 255)
        String name,

        @NotBlank
        @Size(max = 20)
        String unit,

        @NotNull
        @PositiveOrZero
        @Digits(integer = 12, fraction = 3)
        BigDecimal minStock
) {}
