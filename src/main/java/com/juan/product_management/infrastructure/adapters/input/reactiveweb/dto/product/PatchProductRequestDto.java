package com.juan.product_management.infrastructure.adapters.input.reactiveweb.dto.product;

import jakarta.annotation.Nullable;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PatchProductRequestDto {

    @Nullable
    private String description;

    @Nullable
    @Min(value = 1, message = "Product price must be greater than zero.")
    private BigDecimal price;

    @Nullable
    @Min(value = 0, message = "Product stock cannot be negative.")
    private Integer stock;
}
