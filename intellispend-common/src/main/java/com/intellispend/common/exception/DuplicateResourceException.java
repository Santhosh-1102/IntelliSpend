package com.intellispend.common.exception;

import org.springframework.http.HttpStatus;

public class DuplicateResourceException extends BaseAppException {
    public DuplicateResourceException(String message) {
        super(HttpStatus.CONFLICT, "DUPLICATE_RESOURCE", message);
    }
}
