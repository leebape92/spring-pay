package com.example.demo.common;

/**
 * 결제 처리 중 사용자에게 그대로 보여줘도 되는 업무 오류
 * (입력값 오류, PG 거절, 금액 불일치 등)
 */
public class PaymentException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	public PaymentException(String message) {
		super(message);
	}

	public PaymentException(String message, Throwable cause) {
		super(message, cause);
	}
}
