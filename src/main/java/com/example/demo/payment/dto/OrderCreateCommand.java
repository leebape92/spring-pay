package com.example.demo.payment.dto;

import com.example.demo.payment.code.PayChannel;
import com.example.demo.payment.code.PayMethod;

/**
 * 주문 생성에 필요한 값 묶음
 * 각 결제 도메인(card/kakaopay/tosspay) 서비스가 자기 요청값으로 만들어서 PaymentOrderService 에 넘깁니다.
 *
 * @param partnerCode    EXTERNAL 일 때만 사용
 * @param partnerOrderNo EXTERNAL 일 때만 사용
 * @param externalUrl    EXTERNAL 일 때만 사용 (제휴사 주소, 예: http://localhost:8080/external)
 */
public record OrderCreateCommand(
		PayChannel channel,
		PayMethod payMethod,
		String menuId,
		Integer quantity,
		String userId,
		String partnerCode,
		String partnerOrderNo,
		String externalUrl) {
}
