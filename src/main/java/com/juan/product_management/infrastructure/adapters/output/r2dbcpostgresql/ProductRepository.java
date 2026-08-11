package com.juan.product_management.infrastructure.adapters.output.r2dbcpostgresql;

import com.juan.product_management.infrastructure.adapters.output.r2dbcpostgresql.entity.ProductEntity;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;

@Repository
public interface ProductRepository extends ReactiveCrudRepository<ProductEntity, Long> {

    @Query("SELECT * FROM products OFFSET :offset LIMIT :size")
    Flux<ProductEntity> findAllPageable(long offset, int size);
}
