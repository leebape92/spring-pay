package com.example.demo.payment.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.payment.domain.PaymentOrder;
import com.example.demo.payment.dto.PaymentOrderResponse;
import com.example.demo.payment.service.PaymentOrderService;

import lombok.RequiredArgsConstructor;

/**
 * [책임] 결제 주문 조회 API (결제수단 공통)
 * 제휴사는 리다이렉트 파라미터를 그대로 믿지 말고 이 API 로 다시 확인해야 합니다.
 */
@RestController
@RequiredArgsConstructor
public class PaymentOrderApiController {

	private final PaymentOrderService paymentOrderService;

	@GetMapping({ "/api/payments/{orderId}", "/api/external/payments/{orderId}" })
	public ResponseEntity<PaymentOrderResponse> getOrder(@PathVariable("orderId") String orderId) {
		PaymentOrder order = paymentOrderService.getOrder(orderId);
		PaymentOrderResponse body = PaymentOrderResponse.from(order);

		ResponseEntity<PaymentOrderResponse> response = ResponseEntity.ok(body);
		return response;
	}
}
