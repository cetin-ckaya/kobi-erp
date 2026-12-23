package com.kobierp.inventory.product.service;

import com.kobierp.inventory.product.dto.CreateProductRequest;
import com.kobierp.inventory.product.entity.Product;
import com.kobierp.inventory.product.exception.SkuAlreadyUsedException;
import com.kobierp.inventory.product.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// Veritabanı yok, Spring yok: sadece servisin mantığı.
@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    private static final UUID TENANT = UUID.randomUUID();

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    @Test
    void create_savesProductUnderGivenTenantWithTrimmedSku() {
        when(productRepository.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));

        productService.create(TENANT, request(" KLM-001 "));

        ArgumentCaptor<Product> captor = ArgumentCaptor.forClass(Product.class);
        verify(productRepository).save(captor.capture());
        assertEquals(TENANT, captor.getValue().getTenantId());
        assertEquals("KLM-001", captor.getValue().getSku());
    }

    @Test
    void create_rejectsDuplicateSkuInSameTenant() {
        when(productRepository.existsByTenantIdAndSku(TENANT, "KLM-001")).thenReturn(true);

        assertThrows(SkuAlreadyUsedException.class,
                () -> productService.create(TENANT, request("KLM-001")));

        verify(productRepository, never()).save(any());
    }

    private static CreateProductRequest request(String sku) {
        return new CreateProductRequest(sku, "Kurşun Kalem", "ADET", BigDecimal.TEN);
    }
}
