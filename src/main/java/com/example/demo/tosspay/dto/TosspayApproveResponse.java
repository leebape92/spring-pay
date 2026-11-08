package com.example.demo.tosspay.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TosspayApproveResponse {
	private String mId;                  // 상점 아이디(MID)
    private String version;              // Payment 객체 응답 버전
    private String paymentKey;           // 결제 건에 대한 고유한 키 값
    private String status;               // 결제 처리 상태 (DONE, CANCELED 등)
    private String transactionKey;       // 거래 건에 대한 고유한 키 값
    private String orderId;              // 주문번호
    private String orderName;            // 주문명
    private String method;               // 결제 수단 (카드, 가상계좌, 간편결제 등)
    private Long totalAmount;            // 총 결제 금액
    private Long balanceAmount;          // 취소 가능 잔액
    private String requestedAt;          // 결제 요청 시간 (ISO-8601)
    private String approvedAt;           // 결제 승인 시간 (ISO-8601)
    
    // 세부 결제 수단 정보 (선택적)
//    private Card card;                   // 카드로 결제했을 때의 카드 정보
//    private EasyPay easyPay;             // 간편결제로 결제했을 때의 정보 (토스페이, 카카오페이 등)
}
