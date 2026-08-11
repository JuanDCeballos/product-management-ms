package com.juan.product_management.infrastructure.adapters.output.r2dbcpostgresql.mapper;

import com.juan.product_management.domain.model.Product;
import com.juan.product_management.infrastructure.adapters.output.r2dbcpostgresql.entity.ProductEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ProductOutputMapper {

    Product toData(ProductEntity productEntity);

    ProductEntity toEntity(Product product);
}
