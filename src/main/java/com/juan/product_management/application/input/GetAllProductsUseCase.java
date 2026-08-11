package com.juan.product_management.application.input;

import com.juan.product_management.domain.model.Product;
import org.springframework.data.domain.Page;
import reactor.core.publisher.Mono;

public interface GetAllProductsUseCase {

    Mono<Page<Product>> getAll(int page, int size);
}
