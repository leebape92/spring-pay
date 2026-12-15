package com.example.demo.kakaopay.dto;

/**
 * [EXTERNAL] 카카오페이 승인 요청 (제휴사 → 우리 서버)
 *
 * 카카오가 제휴사 페이지(외부주소/approve/test.html?pg_token=xxx)로 고객을 돌려보내면,
 * 제휴사가 받은 pg_token 과 결제준비 때 받은 orderId 를 우리에게 전달합니다.
 */
public record KakaopayExternalApproveRequest(String orderId, String pgToken) {
}
