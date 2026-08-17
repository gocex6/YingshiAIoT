package com.ezviz.aiot.safety.common;

import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.UUID;

@RestControllerAdvice(basePackages = "com.ezviz.aiot.safety")
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiErrorResponse> handleBusinessException(BusinessException exception) {
        String traceId = UUID.randomUUID().toString();
        log.warn("Business exception traceId={}, code={}, message={}", traceId, exception.getCode(), exception.getMessage());
        return ResponseEntity
                .status(exception.getStatus())
                .body(new ApiErrorResponse(exception.getCode(), exception.getMessage(), traceId));
    }

    @ExceptionHandler({IllegalArgumentException.class})
    public ResponseEntity<ApiErrorResponse> handleBadRequest(Exception exception) {
        String traceId = UUID.randomUUID().toString();
        log.warn("Bad request traceId={}, message={}", traceId, exception.getMessage());
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(new ApiErrorResponse("BAD_REQUEST", exception.getMessage(), traceId));
    }

    @ExceptionHandler(com.ezviz.aiot.safety.device.client.EzvizApiException.class)
    public ResponseEntity<ApiErrorResponse> handleEzvizApiException(com.ezviz.aiot.safety.device.client.EzvizApiException exception) {
        String traceId = UUID.randomUUID().toString();
        log.warn("Ezviz API exception traceId={}, code={}, message={}", traceId, exception.getApiCode(), exception.getMessage());
        return ResponseEntity
                .status(HttpStatus.BAD_GATEWAY)
                .body(new ApiErrorResponse("EZVIZ_API_ERROR", exception.getMessage(), traceId));
    }

    @ExceptionHandler({MethodArgumentNotValidException.class, ConstraintViolationException.class})
    public ResponseEntity<ApiErrorResponse> handleValidationException(Exception exception) {
        String traceId = UUID.randomUUID().toString();
        log.warn("Validation exception traceId={}, message={}", traceId, exception.getMessage());
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(new ApiErrorResponse("VALIDATION_ERROR", "请求参数不合法", traceId));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> handleUnexpectedException(Exception exception) {
        String traceId = UUID.randomUUID().toString();
        log.error("Unexpected exception traceId={}", traceId, exception);
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ApiErrorResponse("INTERNAL_ERROR", "服务暂不可用", traceId));
    }
}
