package com.juan.product_management.application.output;

import com.juan.product_management.domain.model.Product;
import reactor.core.publisher.Mono;

import java.util.List;

public interface ProductOutputPort {

    Mono<Product> saveProduct(Product product);

    Mono<List<Product>> getAll(long offset, int size);

    Mono<Void> deleteProductById(Long id);

    Mono<Product> getProductById(Long id);

    Mono<Product> findById(Long id);

    Mono<Long> countAll();
}
