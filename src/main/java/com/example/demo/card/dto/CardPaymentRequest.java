package com.example.demo.card.dto;

/**
 * 카드결제 요청 (화면/제휴사 → 우리 서버)
 *
 * toString 을 재정의해 로그에 카드번호/비밀번호가 찍히지 않게 합니다.
 * (record 는 기본 toString 이 모든 필드를 출력하기 때문)
 */
public record CardPaymentRequest(
		// ---- 주문 ----
		String menuId,
		Integer quantity,
		// ---- 외부 채널 전용 ----
		String partnerCode,
		String partnerOrderNo,
		String externalUrl,        // 제휴사 주소 (승인 후 외부주소 + /approve/test.html 로 이동)
		// ---- 카드 ----
		String cardCompany,        // 카드사 코드 (CardCompany.code)
		String cardNumber,         // 16자리, '-' 없이
		String cardExpiry,         // MM/YY
		String cardHolderName,
		String cardPw,             // 비밀번호 앞 2자리
		Integer installmentMonths) {

	public String maskedCardNumber() {
		String masked = "****";
		if (cardNumber != null && cardNumber.length() >= 8) {
			masked = cardNumber.substring(0, 4) + "-****-****-" + cardNumber.substring(cardNumber.length() - 4);
		}
		return masked;
	}

	public int installment() {
		int months = 0;
		if (installmentMonths != null) {
			months = installmentMonths;
		}
		return months;
	}

	@Override
	public String toString() {
		String text = "CardPaymentRequest[menuId=" + menuId + ", quantity=" + quantity
				+ ", partnerOrderNo=" + partnerOrderNo + ", cardCompany=" + cardCompany
				+ ", cardNumber=" + maskedCardNumber() + ", installmentMonths=" + installmentMonths + "]";
		return text;
	}
}
