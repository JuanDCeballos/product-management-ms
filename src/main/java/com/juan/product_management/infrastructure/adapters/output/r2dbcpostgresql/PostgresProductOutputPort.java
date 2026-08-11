package com.juan.product_management.infrastructure.adapters.output.r2dbcpostgresql;

import com.juan.product_management.application.output.ProductOutputPort;
import com.juan.product_management.domain.model.Product;
import com.juan.product_management.infrastructure.adapters.output.r2dbcpostgresql.mapper.ProductOutputMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.List;

@Component
@RequiredArgsConstructor
public class PostgresProductOutputPort implements ProductOutputPort {

    private final ProductRepository productRepository;
    private final ProductOutputMapper mapper;

    @Override
    public Mono<Product> saveProduct(Product product) {
        return productRepository.save(mapper.toEntity(product))
                .map(mapper::toData);
    }

    @Override
    public Mono<List<Product>> getAll(long offset, int size) {
        return productRepository.findAllPageable(offset, size)
                .map(mapper::toData)
                .collectList();
    }

    @Override
    public Mono<Void> deleteProductById(Long id) {
        return productRepository.deleteById(id);
    }

    @Override
    public Mono<Product> getProductById(Long id) {
        return productRepository.findById(id)
                .map(mapper::toData);
    }

    @Override
    public Mono<Product> findById(Long id) {
        return productRepository.findById(id)
                .map(mapper::toData);
    }

    @Override
    public Mono<Long> countAll() {
        return productRepository.count();
    }
}
