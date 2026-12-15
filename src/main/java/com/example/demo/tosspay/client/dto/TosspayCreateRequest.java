package com.example.demo.tosspay.client.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * 토스페이 결제생성 요청 (우리 서버 → 토스, POST /api/v2/payments)
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record TosspayCreateRequest(
		String apiKey,          // 가맹점 API KEY
		String orderNo,         // 가맹점 주문번호 (가맹점 내 유일해야 함 → 고정값 쓰면 두 번째부터 실패)
		Integer amount,         // 결제 금액
		Integer amountTaxFree,  // 비과세 금액
		String productDesc,     // 상품명
		String retUrl,          // 인증 완료 후 이동 URL
		String retCancelUrl,    // 결제창에서 취소 시 이동 URL
		String resultCallback,  // 결제결과 웹훅 (외부에서 접근 가능한 URL 이어야 하므로 로컬 테스트에선 생략)
		Boolean autoExecute,    // false: 인증 후 가맹점이 execute 호출해야 승인됨
		String callbackVersion) {
}
