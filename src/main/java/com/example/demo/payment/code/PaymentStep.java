package com.example.demo.payment.code;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 결제 처리 단계 (FIN_EPAY_STM.STEP_CD)
 * 단계가 실행될 때마다 FIN_EPAY_STM 에 1행씩 쌓입니다.
 */
@Getter
@RequiredArgsConstructor
public enum PaymentStep {

	READY("10", "결제준비"),
	APPROVE("20", "결제승인"),
	CANCEL("30", "결제취소"),
	FAIL("90", "결제실패");

	private final String code;
	private final String label;

	/** DB 코드값 → enum (없으면 null) */
	public static PaymentStep fromCode(String code) {
		PaymentStep found = null;
		for (PaymentStep value : values()) {
			if (value.code.equals(code)) {
				found = value;
				break;
			}
		}
		return found;
	}
}
