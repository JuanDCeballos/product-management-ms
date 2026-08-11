package com.juan.product_management.infrastructure.adapters.input.reactiveweb.dto;

import lombok.Data;

@Data
public class ApiSuccessResponse<T> {
    private boolean success;
    private T data;

    public ApiSuccessResponse(T data) {
        this.success = true;
        this.data = data;
    }
}
