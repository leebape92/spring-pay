package com.example.demo.kakaopay.client.dto;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;

/**
 * 카카오페이 결제준비 요청 (우리 서버 → 카카오, POST /online/v1/payment/ready)
 * 자바는 camelCase, 카카오 API 는 snake_case → @JsonNaming 으로 자동 변환
 */
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public record KakaopayReadyRequest(
		String cid,
		String partnerOrderId,
		String partnerUserId,
		String itemName,
		Integer quantity,
		Integer totalAmount,
		Integer taxFreeAmount,
		String approvalUrl,
		String cancelUrl,
		String failUrl) {
}
