package com.company.apps.access.web.error;

import com.company.apps.access.domain.model.DuplicateInboundMessageException;
import com.company.apps.access.domain.model.InvalidInboundPaymentMessageException;
import com.company.apps.common.error.ErrorResponse;
import com.company.apps.common.logging.CorrelationContext;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;

@RestControllerAdvice(basePackages = "com.company.apps.access")
public class AccessManagerExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ErrorResponse> handleInvalidRequest(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(error -> error.getField() + " " + error.getDefaultMessage())
                .orElse("Invalid request");
        return error(HttpStatus.BAD_REQUEST, "AWM-ACCESS-REQUEST-001", message);
    }

    @ExceptionHandler(InvalidInboundPaymentMessageException.class)
    ResponseEntity<ErrorResponse> handleInvalidInboundMessage(InvalidInboundPaymentMessageException ex) {
        return error(HttpStatus.UNPROCESSABLE_ENTITY, "AWM-ACCESS-INBOUND-422", ex.getMessage());
    }

    @ExceptionHandler(DuplicateInboundMessageException.class)
    ResponseEntity<ErrorResponse> handleDuplicateInboundMessage(DuplicateInboundMessageException ex) {
        return error(HttpStatus.CONFLICT, "AWM-ACCESS-INBOUND-409", ex.getMessage());
    }

    private ResponseEntity<ErrorResponse> error(HttpStatus status, String code, String message) {
        return ResponseEntity.status(status)
                .body(new ErrorResponse(code, message, CorrelationContext.currentCorrelationId(), Instant.now()));
    }
}
