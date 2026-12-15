package com.example.demo.payment.code;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 결제 유입 채널
 *
 * <pre>
 * INTERNAL : 자사 시스템(카페 메뉴 화면)에서 시작된 결제
 * EXTERNAL : 외부 제휴 시스템(배달앱, 제휴몰 등)이 API로 요청한 결제
 * </pre>
 *
 * 채널이 달라도 PG 호출(ready/approve) 로직은 동일하므로 서비스를 복제하지 않고
 * 이 코드값 하나로 구분합니다. 채널별로 달라지는 것은
 * "진입 API(인증)" 와 "PG 결제창이 끝난 뒤 돌아갈 곳" 뿐입니다.
 * (INTERNAL: 우리 콜백 → 서버가 바로 승인 / EXTERNAL: 외부주소 + /approve/test.html → 제휴사가 승인 API 호출)
 */
@Getter
@RequiredArgsConstructor
public enum PayChannel {

	INTERNAL("I", "자사 채널"),
	EXTERNAL("E", "외부 제휴 채널");

	/** DB/전문 저장용 코드 */
	private final String code;
	private final String label;

	/** DB 코드값 → enum (없으면 null) */
	public static PayChannel fromCode(String code) {
		PayChannel found = null;
		for (PayChannel value : values()) {
			if (value.code.equals(code)) {
				found = value;
				break;
			}
		}
		return found;
	}
}
