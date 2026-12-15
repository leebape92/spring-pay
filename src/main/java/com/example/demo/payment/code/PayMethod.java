package com.example.demo.payment.code;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 결제 수단
 * API(JSON)에서는 enum 이름(CARD, KAKAOPAY, TOSSPAY)을 그대로 사용하고,
 * DB나 기간계 전문에 저장할 때는 code 를 사용합니다.
 */
@Getter
@RequiredArgsConstructor
public enum PayMethod {

	CARD("01", "신용/체크카드"),
	KAKAOPAY("02", "카카오페이"),
	TOSSPAY("03", "토스페이");

	private final String code;
	private final String label;

	/** DB 코드값 → enum (없으면 null) */
	public static PayMethod fromCode(String code) {
		PayMethod found = null;
		for (PayMethod value : values()) {
			if (value.code.equals(code)) {
				found = value;
				break;
			}
		}
		return found;
	}
}
