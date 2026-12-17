package com.tokenledger.common.exception;

import java.time.Instant;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.MethodArgumentNotValidException;
import java.util.stream.Collectors;
import com.tokenledger.wallet.exception.InsufficientWalletBalanceException;
import com.tokenledger.wallet.exception.SpendingLimitExceededException;


@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleResourceNotFound(
            ResourceNotFoundException exception) {

        Map<String, Object> response = Map.of(
                "timestamp", Instant.now(),
                "status", HttpStatus.NOT_FOUND.value(),
                "error", "Not Found",
                "message", exception.getMessage()
        );

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(response);
    }
    @ExceptionHandler(DuplicateResourceException.class)
public ResponseEntity<Map<String, Object>> handleDuplicateResource(
        DuplicateResourceException exception) {

    Map<String, Object> response = Map.of(
            "timestamp", Instant.now(),
            "status", HttpStatus.CONFLICT.value(),
            "error", "Conflict",
            "message", exception.getMessage()
    );

    return ResponseEntity
            .status(HttpStatus.CONFLICT)
            .body(response);
}
@ExceptionHandler(MethodArgumentNotValidException.class)
public ResponseEntity<Map<String, Object>> handleValidationErrors(
        MethodArgumentNotValidException exception) {

    Map<String, String> fieldErrors = exception.getBindingResult()
            .getFieldErrors()
            .stream()
            .collect(Collectors.toMap(
                    error -> error.getField(),
                    error -> error.getDefaultMessage(),
                    (first, second) -> first
            ));

    Map<String, Object> response = Map.of(
            "timestamp", Instant.now(),
            "status", HttpStatus.BAD_REQUEST.value(),
            "error", "Bad Request",
            "details", fieldErrors
    );

    return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(response);
}
@ExceptionHandler(ResourceConflictException.class)
public ResponseEntity<Map<String, String>> handleResourceConflict(
        ResourceConflictException exception) {

    return ResponseEntity
            .status(HttpStatus.CONFLICT)
            .body(Map.of("error", exception.getMessage()));
}
@ExceptionHandler(InsufficientWalletBalanceException.class)
public ResponseEntity<Map<String, Object>> handleInsufficientBalance(
        InsufficientWalletBalanceException exception) {

    return ResponseEntity
            .status(HttpStatus.PAYMENT_REQUIRED)
            .body(Map.of(
                    "timestamp", Instant.now(),
                    "status", HttpStatus.PAYMENT_REQUIRED.value(),
                    "error", "Payment Required",
                    "message", exception.getMessage()
            ));
}

@ExceptionHandler(SpendingLimitExceededException.class)
public ResponseEntity<Map<String, Object>> handleSpendingLimitExceeded(
        SpendingLimitExceededException exception) {

    return ResponseEntity
            .status(HttpStatus.TOO_MANY_REQUESTS)
            .body(Map.of(
                    "timestamp", Instant.now(),
                    "status", HttpStatus.TOO_MANY_REQUESTS.value(),
                    "error", "Spending Limit Exceeded",
                    "message", exception.getMessage()
            ));
}
@ExceptionHandler(IllegalArgumentException.class)
public ResponseEntity<Map<String, Object>> handleIllegalArgument(
        IllegalArgumentException exception) {

    return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(Map.of(
                    "timestamp", Instant.now(),
                    "status", HttpStatus.BAD_REQUEST.value(),
                    "error", "Bad Request",
                    "message", exception.getMessage()
            ));
}
}