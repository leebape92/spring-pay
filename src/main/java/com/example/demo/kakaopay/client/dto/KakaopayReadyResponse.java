package com.example.demo.kakaopay.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;

/**
 * 카카오페이 결제준비 응답 (카카오 → 우리 서버)
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public record KakaopayReadyResponse(
		String tid,                  // 결제 고유번호 → 승인 시 필요
		String nextRedirectAppUrl,
		String nextRedirectMobileUrl,
		String nextRedirectPcUrl,    // PC 웹 결제창 URL
		String createdAt) {
}
