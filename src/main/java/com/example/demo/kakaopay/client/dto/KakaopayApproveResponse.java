package com.example.demo.kakaopay.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;

/**
 * 카카오페이 결제승인 응답 (카카오 → 우리 서버)
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public record KakaopayApproveResponse(
		String aid,                // 요청 고유번호
		String tid,
		String cid,
		String partnerOrderId,
		String partnerUserId,
		String paymentMethodType,  // MONEY / CARD
		Amount amount,
		String itemName,
		Integer quantity,
		String createdAt,
		String approvedAt) {

	@JsonIgnoreProperties(ignoreUnknown = true)
	@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
	public record Amount(Integer total, Integer taxFree, Integer vat, Integer point, Integer discount) {
	}
}
