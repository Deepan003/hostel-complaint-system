package com.deepan.hostelcomplaints.web;

import com.deepan.hostelcomplaints.exception.BadRequestException;
import com.deepan.hostelcomplaints.exception.ForbiddenException;
import com.deepan.hostelcomplaints.exception.NotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.Instant;
import java.util.List;

/**
 * One place that turns exceptions into clean JSON errors with the right HTTP status,
 * instead of every controller method needing its own try/catch.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    public record ApiError(int status, String error, List<String> details, Instant timestamp) {
        static ResponseEntity<ApiError> of(HttpStatus status, String error, List<String> details) {
            return ResponseEntity.status(status)
                    .body(new ApiError(status.value(), error, details, Instant.now()));
        }
    }

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ApiError> notFound(NotFoundException e) {
        return ApiError.of(HttpStatus.NOT_FOUND, e.getMessage(), List.of());
    }

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ApiError> badRequest(BadRequestException e) {
        return ApiError.of(HttpStatus.BAD_REQUEST, e.getMessage(), List.of());
    }

    @ExceptionHandler(ForbiddenException.class)
    public ResponseEntity<ApiError> forbidden(ForbiddenException e) {
        return ApiError.of(HttpStatus.FORBIDDEN, e.getMessage(), List.of());
    }

    /** @Valid failed, e.g. blank title or bad email. Lists every broken field. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> validation(MethodArgumentNotValidException e) {
        List<String> details = e.getBindingResult().getFieldErrors().stream()
                .map(f -> f.getField() + " " + f.getDefaultMessage())
                .toList();
        return ApiError.of(HttpStatus.BAD_REQUEST, "Validation failed", details);
    }

    /** Broken JSON, or an unknown enum value like "category": "GARDEN". */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> unreadable(HttpMessageNotReadableException e) {
        return ApiError.of(HttpStatus.BAD_REQUEST, "Request body is missing or invalid", List.of());
    }

    /** e.g. /api/complaints?status=DONE or /api/complaints/abc */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiError> typeMismatch(MethodArgumentTypeMismatchException e) {
        return ApiError.of(HttpStatus.BAD_REQUEST, "Invalid value for '" + e.getName() + "'", List.of());
    }
}
