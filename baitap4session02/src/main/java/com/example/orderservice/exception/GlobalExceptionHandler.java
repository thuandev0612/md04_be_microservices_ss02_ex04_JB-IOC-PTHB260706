package com.example.orderservice.exception;

import com.example.orderservice.dto.ApiResponseError;
import java.time.LocalDateTime;
import java.time.ZoneId;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final ZoneId ERROR_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponseError> handleNotFound(ResourceNotFoundException exception) {
        return error(HttpStatus.NOT_FOUND, exception.getMessage());
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiResponseError> handleInvalidArgument(MethodArgumentTypeMismatchException exception) {
        return error(HttpStatus.BAD_REQUEST, "Tham số " + exception.getName() + " phải là số nguyên hợp lệ.");
    }

    private ResponseEntity<ApiResponseError> error(HttpStatus status, String message) {
        LocalDateTime timestamp = LocalDateTime.now(ERROR_ZONE);
        ApiResponseError body = new ApiResponseError(timestamp, status.value(), status.getReasonPhrase(), message);
        return ResponseEntity.status(status).body(body);
    }
}
