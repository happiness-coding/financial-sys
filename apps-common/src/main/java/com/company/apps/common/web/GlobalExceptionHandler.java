package com.company.apps.common.web;

import com.company.apps.common.error.ErrorResponse;
import com.company.apps.common.logging.CorrelationContext;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;

@RestControllerAdvice(basePackages = "com.company.apps")
public class GlobalExceptionHandler {

    @ExceptionHandler(IllegalArgumentException.class)
    ResponseEntity<ErrorResponse> handleBadRequest(IllegalArgumentException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ErrorResponse("AWM-COMMON-VALIDATION-001", ex.getMessage(),
                        CorrelationContext.currentCorrelationId(), Instant.now()));
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<ErrorResponse> handleUnexpected(Exception ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponse("AWM-COMMON-UNEXPECTED-001", "Unexpected server error",
                        CorrelationContext.currentCorrelationId(), Instant.now()));
    }
}
