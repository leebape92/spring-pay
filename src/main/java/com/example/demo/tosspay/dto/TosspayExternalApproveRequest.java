package com.example.demo.tosspay.dto;

/**
 * [EXTERNAL] 토스페이 승인 요청 (제휴사 → 우리 서버)
 *
 * 토스가 제휴사 페이지(외부주소/approve/test.html?status=PAY_APPROVED&orderNo=...)로 고객을 돌려보내면,
 * 제휴사가 받은 파라미터를 우리에게 전달합니다.
 *
 * @param orderId 우리 주문번호 (토스 orderNo 와 같은 값)
 * @param status  토스 인증 상태 (PAY_APPROVED 등)
 */
public record TosspayExternalApproveRequest(String orderId, String status) {
}
