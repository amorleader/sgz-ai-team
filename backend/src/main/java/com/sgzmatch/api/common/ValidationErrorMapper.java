package com.sgzmatch.api.common;

import org.springframework.web.bind.MethodArgumentNotValidException;

public final class ValidationErrorMapper {

    private ValidationErrorMapper() {
    }

    public static String firstError(MethodArgumentNotValidException ex) {
        if (ex.getBindingResult().getFieldError() == null) {
            return "Invalid request";
        }
        return ex.getBindingResult().getFieldError().getField() + ": "
            + ex.getBindingResult().getFieldError().getDefaultMessage();
    }
}
