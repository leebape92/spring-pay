package com.example.demo.common;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import lombok.extern.slf4j.Slf4j;

/**
 * REST API 공통 오류 응답 → { "message": "..." }
 * 화면(jQuery)에서는 xhr.responseJSON.message 를 alert 하면 됩니다.
 */
@Slf4j
@RestControllerAdvice(annotations = RestController.class)
public class ApiExceptionHandler {

	@ExceptionHandler(PaymentException.class)
	public ResponseEntity<Map<String, String>> handlePayment(PaymentException e) {
		log.warn("[결제 오류] {}", e.getMessage());
		ResponseEntity<Map<String, String>> response = ResponseEntity.badRequest()
				.body(Map.of("message", e.getMessage()));
		return response;
	}

	/** JSON 형식 오류 등 */
	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ResponseEntity<Map<String, String>> handleBadRequest(HttpMessageNotReadableException e) {
		log.warn("[요청 형식 오류] {}", e.getMessage());
		ResponseEntity<Map<String, String>> response = ResponseEntity.badRequest()
				.body(Map.of("message", "요청 형식이 올바르지 않습니다."));
		return response;
	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<Map<String, String>> handleUnknown(Exception e) {
		log.error("[시스템 오류]", e);
		ResponseEntity<Map<String, String>> response = ResponseEntity.internalServerError()
				.body(Map.of("message", "결제 처리 중 시스템 오류가 발생했습니다."));
		return response;
	}
}
