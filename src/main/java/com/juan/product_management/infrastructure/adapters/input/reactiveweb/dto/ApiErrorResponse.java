package com.juan.product_management.infrastructure.adapters.input.reactiveweb.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ApiErrorResponse {

    @Builder.Default
    private boolean success = false;
    private String errorMessage;
    private Object details;
    private String timestamp;
    private String path;
}
