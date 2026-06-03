package com.ledger.eventgateway.util;

import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.time.OffsetDateTime;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<?> handleValidation(MethodArgumentNotValidException ex) {
        var body = Map.of(
                "timestamp", OffsetDateTime.now().toString(),
                "traceId", MDC.get("traceId"),
                "status", 400,
                "error", "Bad Request",
                "message", ex.getBindingResult().getAllErrors().get(0).getDefaultMessage()
        );
        return ResponseEntity.badRequest().body(body);
    }

    @ExceptionHandler(AccountUnavailableException.class)
    public ResponseEntity<?> handleAccountUnavailable(AccountUnavailableException ex) {
        var body = Map.of(
                "timestamp", OffsetDateTime.now().toString(),
                "traceId", MDC.get("traceId"),
                "status", 503,
                "error", "Service Unavailable",
                "message", ex.getMessage()
        );
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(body);
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<?> handleNotFound(ResourceNotFoundException ex) {
        var body = Map.of(
                "timestamp", OffsetDateTime.now().toString(),
                "traceId", MDC.get("traceId"),
                "status", 404,
                "error", "Not Found",
                "message", ex.getMessage()
        );
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> handleOther(Exception ex) {
        var body = Map.of(
                "timestamp", OffsetDateTime.now().toString(),
                "traceId", MDC.get("traceId"),
                "status", 500,
                "error", "Internal Server Error",
                "message", ex.getMessage()
        );
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
    }
}
