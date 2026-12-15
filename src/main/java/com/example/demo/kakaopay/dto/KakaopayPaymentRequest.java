package com.example.demo.kakaopay.dto;

/**
 * 카카오페이 결제 요청 (화면/제휴사 → 우리 서버)
 * 가격은 받지 않습니다. 서버가 menuId 로 메뉴판에서 단가를 찾아 계산합니다.
 *
 * @param partnerCode    EXTERNAL 전용
 * @param partnerOrderNo EXTERNAL 전용
 * @param externalUrl    EXTERNAL 전용 (제휴사 주소, 결제 후 이 주소 아래 /approve/test.html 등으로 돌아감)
 */
public record KakaopayPaymentRequest(
		String menuId,
		Integer quantity,
		String partnerCode,
		String partnerOrderNo,
		String externalUrl) {
}
