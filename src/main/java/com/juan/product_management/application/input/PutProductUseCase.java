package com.juan.product_management.application.input;

import com.juan.product_management.domain.model.Product;
import reactor.core.publisher.Mono;

public interface PutProductUseCase {
    
    Mono<Product> putProduct(Long id, Product product);
}
