package com.example.demo.payment.code;

/**
 * 외부(제휴사) 채널에서 결제가 끝난 뒤 고객을 돌려보낼 제휴사 페이지 경로
 *
 * 최종 주소 = 제휴사가 넘겨준 externalUrl + 아래 경로
 * 예) http://localhost:8080/external + /approve/test.html
 */
public final class ExternalPagePath {

	/** 승인 페이지 : 카카오(pg_token) / 토스(status, orderNo) 파라미터가 붙어서 들어옴 */
	public static final String APPROVE = "/approve.html";
	/** 취소 페이지 : 고객이 결제창에서 취소 */
	public static final String CANCEL = "/cancel.html";
	/** 실패 페이지 : 결제시간 초과 등 */
	public static final String FAIL = "/fail.html";

	private ExternalPagePath() {
	}
}
