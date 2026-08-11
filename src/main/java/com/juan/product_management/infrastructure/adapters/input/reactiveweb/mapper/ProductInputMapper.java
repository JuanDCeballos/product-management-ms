package com.juan.product_management.infrastructure.adapters.input.reactiveweb.mapper;

import com.juan.product_management.domain.model.Product;
import com.juan.product_management.infrastructure.adapters.input.reactiveweb.dto.product.ProductRequestDto;
import com.juan.product_management.infrastructure.adapters.input.reactiveweb.dto.product.ProductResponseDto;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ProductInputMapper {

    Product toProduct(ProductRequestDto productRequest);

    ProductResponseDto toProductResponse(Product product);
}
