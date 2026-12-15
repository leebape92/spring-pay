package com.example.demo.tosspay.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * 토스페이 가맹점 결제승인 응답 (토스 → 우리 서버, 필요한 필드만 매핑)
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record TosspayExecuteResponse(
		Integer code,            // 0: 성공, -1: 실패
		String errorCode,
		String msg,
		String mode,             // LIVE / TEST
		String orderNo,
		Long amount,             // 결제 요청 총액
		Long paidAmount,         // 할인 제외 실결제액
		String approvalTime,     // yyyy-MM-dd HH:mm:ss
		String payMethod,        // TOSS_MONEY / CARD
		String payToken,
		String transactionId,    // 영수증/환불 시 사용
		String cardCompanyName,
		String cardAuthorizationNo) {
}
