package com.example.demo.tosspay.client.dto;

/**
 * 토스페이 가맹점 결제승인 요청 (우리 서버 → 토스, POST /api/v2/execute)
 * autoExecute=false 로 생성한 결제는 고객 인증(PAY_APPROVED) 후 이 API 를 호출해야 최종 승인됩니다.
 */
public record TosspayExecuteRequest(String apiKey, String payToken, String orderNo) {
}
