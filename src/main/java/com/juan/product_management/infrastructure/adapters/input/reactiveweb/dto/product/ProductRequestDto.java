package com.juan.product_management.infrastructure.adapters.input.reactiveweb.dto.product;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ProductRequestDto {

    @NotBlank(message = "Product name is required.")
    private String name;

    @NotBlank(message = "Product description is required.")
    private String description;

    @NotNull(message = "Product price is required.")
    @Min(value = 1, message = "Product price must be greater than zero.")
    private BigDecimal price;

    @NotNull(message = "Product stock is required.")
    @Min(value = 0, message = "Product stock cannot be negative.")
    private Integer stock;

    @NotBlank(message = "Product SKU is required.")
    private String sku;
}
