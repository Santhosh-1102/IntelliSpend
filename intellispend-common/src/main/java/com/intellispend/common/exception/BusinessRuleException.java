package com.intellispend.common.exception;

import org.springframework.http.HttpStatus;

public class BusinessRuleException extends BaseAppException {
    public BusinessRuleException(String message) {
        super(HttpStatus.BAD_REQUEST, "BUSINESS_RULE_VIOLATION", message);
    }
}
