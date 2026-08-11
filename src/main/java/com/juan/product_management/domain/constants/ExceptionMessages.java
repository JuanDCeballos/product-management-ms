package com.juan.product_management.domain.constants;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum ExceptionMessages {

    PRODUCT_NOT_FOUND(404, "Product not found"),
    PAGE_NUMBER(400, "Page number must be greater than or equal to 0"),
    PAGE_SIZE(400, "Size must be between 1 and 20");

    private final int statusCode;
    private final String message;
}
