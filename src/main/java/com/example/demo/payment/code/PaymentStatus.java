package com.example.demo.payment.code;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum PaymentStatus {

	READY("10", "결제대기"),
	APPROVED("20", "결제완료"),
	CANCELED("30", "결제취소"),
	FAILED("90", "결제실패");

	private final String code;
	private final String label;

	/** DB 코드값 → enum (없으면 null) */
	public static PaymentStatus fromCode(String code) {
		PaymentStatus found = null;
		for (PaymentStatus value : values()) {
			if (value.code.equals(code)) {
				found = value;
				break;
			}
		}
		return found;
	}
}
