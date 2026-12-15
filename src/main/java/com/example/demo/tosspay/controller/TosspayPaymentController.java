package com.example.demo.tosspay.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.payment.code.PayChannel;
import com.example.demo.payment.domain.PaymentOrder;
import com.example.demo.payment.dto.OrderIdRequest;
import com.example.demo.payment.dto.PaymentOrderResponse;
import com.example.demo.tosspay.dto.TosspayExternalApproveRequest;
import com.example.demo.tosspay.dto.TosspayPaymentRequest;
import com.example.demo.tosspay.dto.TosspayPaymentResponse;
import com.example.demo.tosspay.service.TosspayService;

import lombok.RequiredArgsConstructor;

/**
 * [책임] 토스페이 HTTP API 수신 (화면/제휴사 → 우리 서버)
 *
 * INTERNAL / EXTERNAL 은 URL 로 구분하고 서비스에는 PayChannel 코드로 넘깁니다.
 * EXTERNAL 은 토스 결제창이 제휴사 페이지로 돌아가므로, 승인/취소도 제휴사가 API 로 알려줍니다.
 */
@RestController
@RequiredArgsConstructor
public class TosspayPaymentController {

	private final TosspayService tosspayService;

	// ---------------- INTERNAL ----------------

	/** 결제생성 (자사 채널) */
	@PostMapping("/api/tosspay/ready")
	public ResponseEntity<TosspayPaymentResponse> readyInternal(@RequestBody TosspayPaymentRequest request) {
		TosspayPaymentResponse body = tosspayService.ready(PayChannel.INTERNAL, request);

		ResponseEntity<TosspayPaymentResponse> response = ResponseEntity.ok(body);
		return response;
	}

	// ---------------- EXTERNAL ----------------
	// TODO 운영: /api/external/** 제휴사 인증 헤더 검증

	/** 결제생성 (외부 채널) */
	@PostMapping("/api/external/tosspay/ready")
	public ResponseEntity<TosspayPaymentResponse> readyExternal(@RequestBody TosspayPaymentRequest request) {
		TosspayPaymentResponse body = tosspayService.ready(PayChannel.EXTERNAL, request);

		ResponseEntity<TosspayPaymentResponse> response = ResponseEntity.ok(body);
		return response;
	}

	/** 승인 (제휴사 approve 페이지에서 status 전달) */
	@PostMapping("/api/external/tosspay/approve")
	public ResponseEntity<PaymentOrderResponse> approveExternal(@RequestBody TosspayExternalApproveRequest request) {
		PaymentOrder order = tosspayService.approve(request.orderId(), request.status(), request.orderId());
		PaymentOrderResponse body = PaymentOrderResponse.from(order);

		ResponseEntity<PaymentOrderResponse> response = ResponseEntity.ok(body);
		return response;
	}

	/** 취소 알림 (제휴사 cancel 페이지) */
	@PostMapping("/api/external/tosspay/cancel")
	public ResponseEntity<PaymentOrderResponse> cancelExternal(@RequestBody OrderIdRequest request) {
		PaymentOrder order = tosspayService.cancel(request.orderId());
		PaymentOrderResponse body = PaymentOrderResponse.from(order);

		ResponseEntity<PaymentOrderResponse> response = ResponseEntity.ok(body);
		return response;
	}
}
