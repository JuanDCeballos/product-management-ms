package com.juan.product_management.application.input;

import com.juan.product_management.domain.model.Product;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;

public interface PatchProductUseCase {

    Mono<Product> patchProduct(Long id, String description, BigDecimal price, Integer stock);
}
