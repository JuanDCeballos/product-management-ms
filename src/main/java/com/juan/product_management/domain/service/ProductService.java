package com.juan.product_management.domain.service;

import com.juan.product_management.application.input.*;
import com.juan.product_management.application.output.ProductOutputPort;
import com.juan.product_management.domain.constants.ExceptionMessages;
import com.juan.product_management.domain.exceptions.BusinessException;
import com.juan.product_management.domain.model.Product;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService implements
        CreateProductUseCase, GetAllProductsUseCase, DeleteProductByIdUseCase, GetProductByIdUseCase,
        PatchProductUseCase, PutProductUseCase {

    private final ProductOutputPort productOutputPort;

    @Override
    public Mono<Product> createProduct(Product product) {
        return productOutputPort.saveProduct(product);
    }

    @Override
    public Mono<Page<Product>> getAll(int page, int size) {
        long offset = (long) page * size;
        Pageable pageable = PageRequest.of(page, size);

        return productOutputPort.countAll().zipWith(productOutputPort.getAll(offset, size),
                (count, items) -> new PageImpl<>(items, pageable, count)
        );
    }

    @Override
    public Mono<Void> deleteProductById(Long id) {
        return productOutputPort.deleteProductById(id);
    }

    @Override
    public Mono<Product> getProductById(Long id) {
        return productOutputPort.getProductById(id)
                .switchIfEmpty(Mono.error(new BusinessException(ExceptionMessages.PRODUCT_NOT_FOUND)));
    }

    @Override
    public Mono<Product> patchProduct(Long id, String description, BigDecimal price, Integer stock) {
        return productOutputPort.findById(id)
                .switchIfEmpty(Mono.error(new BusinessException(ExceptionMessages.PRODUCT_NOT_FOUND)))
                .flatMap(existingProduct -> {
                    if (description != null) existingProduct.setDescription(description);
                    if (price != null) existingProduct.setPrice(price);
                    if (stock != null) existingProduct.setStock(stock);

                    return productOutputPort.saveProduct(existingProduct);
                });
    }

    @Override
    public Mono<Product> putProduct(Long id, Product product) {
        return productOutputPort.findById(id)
                .switchIfEmpty(Mono.error(new BusinessException(ExceptionMessages.PRODUCT_NOT_FOUND)))
                .flatMap(existingProduct -> {
                    existingProduct.setName(product.getName());
                    existingProduct.setDescription(product.getDescription());
                    existingProduct.setPrice(product.getPrice());
                    existingProduct.setStock(product.getStock());
                    existingProduct.setSku(product.getSku());

                    return productOutputPort.saveProduct(existingProduct);
                });
    }
}
