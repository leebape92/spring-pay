package com.example.demo.kakaopay.client.dto;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;

/**
 * 카카오페이 결제승인 요청 (우리 서버 → 카카오, POST /online/v1/payment/approve)
 * cid, partner_order_id, partner_user_id 는 ready 때 보낸 값과 같아야 합니다.
 */
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public record KakaopayApproveRequest(
		String cid,
		String tid,
		String partnerOrderId,
		String partnerUserId,
		String pgToken) {
}
