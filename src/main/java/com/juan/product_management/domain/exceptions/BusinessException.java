package com.juan.product_management.domain.exceptions;

import com.juan.product_management.domain.constants.ExceptionMessages;
import lombok.Getter;

@Getter
public class BusinessException extends RuntimeException {

    private final ExceptionMessages exceptionMessages;

    public BusinessException(ExceptionMessages exceptionMessages) {
        super(exceptionMessages.getMessage());
        this.exceptionMessages = exceptionMessages;
    }
}
