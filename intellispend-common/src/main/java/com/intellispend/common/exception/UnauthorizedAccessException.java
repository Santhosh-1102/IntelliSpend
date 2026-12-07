package com.intellispend.common.exception;

import org.springframework.http.HttpStatus;

public class UnauthorizedAccessException extends BaseAppException {
    public UnauthorizedAccessException(String message) {
        super(HttpStatus.FORBIDDEN, "FORBIDDEN", message);
    }
}
