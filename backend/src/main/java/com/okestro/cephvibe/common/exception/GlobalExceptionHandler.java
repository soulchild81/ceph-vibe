package com.okestro.cephvibe.common.exception;

import com.okestro.cephvibe.common.dto.ApiErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientResponseException;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(CephDashboardException.class)
    ResponseEntity<ApiErrorResponse> handleCeph(CephDashboardException ex, HttpServletRequest request) {
        log.warn("Ceph dashboard integration failed: {}", ex.getMessage());
        return ResponseEntity
                .status(HttpStatus.BAD_GATEWAY)
                .body(new ApiErrorResponse(ex.getMessage(), request.getRequestURI(), null));
    }

    @ExceptionHandler(ResourceAccessException.class)
    ResponseEntity<ApiErrorResponse> handleResourceAccess(ResourceAccessException ex, HttpServletRequest request) {
        Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
        log.warn("Ceph Dashboard network error: {}", cause.getMessage());
        return ResponseEntity
                .status(HttpStatus.BAD_GATEWAY)
                .body(new ApiErrorResponse(
                        "Ceph Dashboard에 연결할 수 없습니다. ceph.dashboard.base-url·네트워크·방화벽을 확인하세요.",
                        request.getRequestURI(),
                        cause.getMessage()));
    }

    @ExceptionHandler(RestClientResponseException.class)
    ResponseEntity<ApiErrorResponse> handleRestClient(RestClientResponseException ex, HttpServletRequest request) {
        log.warn("Upstream Ceph HTTP {} : {}", ex.getStatusCode().value(), ex.getMessage());
        String detail = ex.getResponseBodyAsString();
        if (detail != null && detail.length() > 500) {
            detail = detail.substring(0, 500) + "...";
        }
        return ResponseEntity
                .status(HttpStatus.BAD_GATEWAY)
                .body(new ApiErrorResponse(
                        "Ceph Dashboard 응답 오류 (" + ex.getStatusCode().value() + ")",
                        request.getRequestURI(),
                        detail));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ApiErrorResponse> handleValidation(MethodArgumentNotValidException ex,
                                                      HttpServletRequest request) {
        String msg = ex.getBindingResult().getFieldErrors().stream()
                .map(err -> err.getField() + ": " + err.getDefaultMessage())
                .findFirst()
                .orElse("유효하지 않은 요청입니다.");
        return ResponseEntity.badRequest()
                .body(new ApiErrorResponse(msg, request.getRequestURI(), null));
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<ApiErrorResponse> handleGeneric(Exception ex, HttpServletRequest request) {
        log.error("Unexpected error on {}", request.getRequestURI(), ex);
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ApiErrorResponse("내부 서버 오류", request.getRequestURI(), null));
    }
}
