package com.example.demo.card.dto;

/**
 * 카드결제 응답
 *
 * @param redirectUrl INTERNAL: 우리 결과 페이지 / EXTERNAL: 외부주소 + /approve/test.html
 */
public record CardPaymentResponse(String orderId, String approvalNo, String redirectUrl) {
}
