package com.kobierp.inventory.product.repository;

import com.kobierp.inventory.product.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

// Kural: her sorgu tenantId ile filtrelenir. findAll() / findById() kullanmayın.
public interface ProductRepository extends JpaRepository<Product, UUID> {

    boolean existsByTenantIdAndSku(UUID tenantId, String sku);

    List<Product> findByTenantIdOrderBySku(UUID tenantId);
}
