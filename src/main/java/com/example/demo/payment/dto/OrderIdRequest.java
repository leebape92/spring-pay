package com.example.demo.payment.dto;

/**
 * [EXTERNAL] 주문번호만 전달하는 요청 (제휴사 → 우리 서버)
 * 제휴사 취소/실패 페이지에서 결제 취소·실패를 우리에게 알릴 때 사용
 */
public record OrderIdRequest(String orderId) {
}
