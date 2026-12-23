package com.kobierp.inventory.product.service;

import com.kobierp.inventory.product.dto.CreateProductRequest;
import com.kobierp.inventory.product.dto.ProductResponse;
import com.kobierp.inventory.product.entity.Product;
import com.kobierp.inventory.product.exception.SkuAlreadyUsedException;
import com.kobierp.inventory.product.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ProductService {
    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Transactional
    public ProductResponse create(UUID tenantId, CreateProductRequest request) {
        String sku = request.sku().strip();

        // Anlaşılır hata mesajı için ön kontrol. Aynı anda gelen iki istekte
        // asıl güvence veritabanındaki UNIQUE (tenant_id, sku) kısıtıdır.
        if (productRepository.existsByTenantIdAndSku(tenantId, sku)) {
            throw new SkuAlreadyUsedException(sku);
        }

        Product product = productRepository.save(new Product(
                tenantId,
                sku,
                request.name().strip(),
                request.unit().strip(),
                request.minStock()
        ));

        return ProductResponse.from(product);
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> list(UUID tenantId) {
        return productRepository.findByTenantIdOrderBySku(tenantId).stream()
                .map(ProductResponse::from)
                .toList();
    }
}
