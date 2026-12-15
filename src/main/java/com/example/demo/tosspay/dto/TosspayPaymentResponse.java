package com.example.demo.tosspay.dto;

/**
 * 토스페이 결제 요청 응답 (우리 서버 → 화면/제휴사)
 *
 * @param redirectUrl 토스페이 결제창 URL (화면은 여기로 이동만 하면 됨)
 */
public record TosspayPaymentResponse(String orderId, String payToken, String redirectUrl) {
}
