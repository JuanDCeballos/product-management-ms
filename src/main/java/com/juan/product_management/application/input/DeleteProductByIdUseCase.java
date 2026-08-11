package com.juan.product_management.application.input;

import reactor.core.publisher.Mono;

public interface DeleteProductByIdUseCase {

    Mono<Void> deleteProductById(Long id);
}
