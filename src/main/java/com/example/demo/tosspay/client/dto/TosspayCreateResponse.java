package com.example.demo.tosspay.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * 토스페이 결제생성 응답 (토스 → 우리 서버)
 * 주의: 토스페이는 실패해도 HTTP 200 + code = -1 로 응답하므로 code 를 꼭 확인해야 합니다.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record TosspayCreateResponse(
		Integer code,          // 0: 성공, -1: 실패
		String checkoutPage,   // 고객을 보낼 결제창 URL (카카오의 next_redirect_pc_url 역할)
		String payToken,       // 토스 결제 고유 토큰 (카카오의 tid 역할)
		String msg,
		String errorCode) {
}
