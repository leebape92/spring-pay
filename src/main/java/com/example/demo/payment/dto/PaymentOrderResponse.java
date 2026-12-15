package com.example.demo.payment.dto;

import java.time.LocalDateTime;

import com.example.demo.payment.domain.PaymentOrder;

/**
 * 결제 주문 조회 응답 (외부 제휴사 결과 조회 / 디버깅용)
 */
public record PaymentOrderResponse(
		String orderId,
		String channel,
		String payMethod,
		String status,
		String itemName,
		int quantity,
		int totalAmount,
		String approvalNo,
		LocalDateTime approvedAt,
		String failReason,
		String partnerOrderNo) {

	public static PaymentOrderResponse from(PaymentOrder o) {
		PaymentOrderResponse response = new PaymentOrderResponse(o.getOrderId(), o.getChannel().name(),
				o.getPayMethod().name(), o.getStatus().name(), o.getItemName(), o.getQuantity(), o.getTotalAmount(),
				o.getApprovalNo(), o.getApprovedAt(), o.getFailReason(), o.getPartnerOrderNo());
		return response;
	}
}
