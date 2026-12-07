package com.intellispend.common.exception;

import org.springframework.http.HttpStatus;

public class ExternalServiceException extends BaseAppException {
    public ExternalServiceException(String message) {
        super(HttpStatus.BAD_GATEWAY, "EXTERNAL_SERVICE_ERROR", message);
    }
}
