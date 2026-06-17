package com.example.backend.config;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

/**
 * 전역 예외 핸들러.
 * @Valid 검증 실패 시 Spring 기본 HTML 응답 대신 JSON 형태로 첫 번째 오류 메시지를 반환한다.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Jakarta Bean Validation(@Valid) 실패를 처리한다.
     * DTO 필드의 첫 번째 검증 오류 메시지를 400 Bad Request로 반환한다.
     *
     * @param ex 검증 실패 예외 (필드별 오류 목록 포함)
     * @return 첫 번째 오류 메시지를 담은 JSON 응답
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<?> handleValidation(MethodArgumentNotValidException ex) {
        // 첫 번째 필드 오류 메시지를 추출한다 (없으면 기본 메시지 사용)
        String message = ex.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(fe -> fe.getDefaultMessage())
                .orElse("입력값이 올바르지 않습니다.");
        return ResponseEntity.badRequest().body(Map.of("message", message));
    }
}
