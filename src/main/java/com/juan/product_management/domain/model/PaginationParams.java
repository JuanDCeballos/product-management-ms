package com.juan.product_management.domain.model;

import com.juan.product_management.domain.constants.ExceptionMessages;
import com.juan.product_management.domain.exceptions.BusinessException;
import lombok.Value;

@Value
public class PaginationParams {
    private int page;
    private int size;

    public void validate() {
        if (page < 0) {
            throw new BusinessException(ExceptionMessages.PAGE_NUMBER);
        }
        if (size <= 0 || size > 20) {
            throw new BusinessException(ExceptionMessages.PAGE_SIZE);
        }
    }
}
