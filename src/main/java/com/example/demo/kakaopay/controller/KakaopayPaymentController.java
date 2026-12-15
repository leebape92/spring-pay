package com.example.demo.kakaopay.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.kakaopay.dto.KakaopayExternalApproveRequest;
import com.example.demo.kakaopay.dto.KakaopayPaymentRequest;
import com.example.demo.kakaopay.dto.KakaopayPaymentResponse;
import com.example.demo.kakaopay.service.KakaopayService;
import com.example.demo.payment.code.PayChannel;
import com.example.demo.payment.domain.PaymentOrder;
import com.example.demo.payment.dto.OrderIdRequest;
import com.example.demo.payment.dto.PaymentOrderResponse;

import lombok.RequiredArgsConstructor;

/**
 * [책임] 카카오페이 HTTP API 수신 (화면/제휴사 → 우리 서버)
 *
 * INTERNAL / EXTERNAL 은 URL 로 구분하고 서비스에는 PayChannel 코드로 넘깁니다.
 * EXTERNAL 은 카카오 결제창이 제휴사 페이지로 돌아가므로, 승인/취소/실패도 제휴사가 API 로 알려줍니다.
 */
@RestController
@RequiredArgsConstructor
public class KakaopayPaymentController {

	private final KakaopayService kakaopayService;

	// ---------------- INTERNAL ----------------

	/** 결제준비 (자사 채널) */
	@PostMapping("/api/kakaopay/ready")
	public ResponseEntity<KakaopayPaymentResponse> readyInternal(@RequestBody KakaopayPaymentRequest request) {
		KakaopayPaymentResponse body = kakaopayService.ready(PayChannel.INTERNAL, request);

		ResponseEntity<KakaopayPaymentResponse> response = ResponseEntity.ok(body);
		return response;
	}

	// ---------------- EXTERNAL ----------------
	// TODO 운영: /api/external/** 제휴사 인증 헤더 검증

	/** 결제준비 (외부 채널) */
	@PostMapping("/api/external/kakaopay/ready")
	public ResponseEntity<KakaopayPaymentResponse> readyExternal(@RequestBody KakaopayPaymentRequest request) {
		KakaopayPaymentResponse body = kakaopayService.ready(PayChannel.EXTERNAL, request);

		ResponseEntity<KakaopayPaymentResponse> response = ResponseEntity.ok(body);
		return response;
	}

	/** 승인 (제휴사 approve 페이지에서 pg_token 전달) */
	@PostMapping("/api/external/kakaopay/approve")
	public ResponseEntity<PaymentOrderResponse> approveExternal(@RequestBody KakaopayExternalApproveRequest request) {
		PaymentOrder order = kakaopayService.approve(request.orderId(), request.pgToken());
		PaymentOrderResponse body = PaymentOrderResponse.from(order);

		ResponseEntity<PaymentOrderResponse> response = ResponseEntity.ok(body);
		return response;
	}

	/** 취소 알림 (제휴사 cancel 페이지) */
	@PostMapping("/api/external/kakaopay/cancel")
	public ResponseEntity<PaymentOrderResponse> cancelExternal(@RequestBody OrderIdRequest request) {
		PaymentOrder order = kakaopayService.cancel(request.orderId());
		PaymentOrderResponse body = PaymentOrderResponse.from(order);

		ResponseEntity<PaymentOrderResponse> response = ResponseEntity.ok(body);
		return response;
	}

	/** 실패 알림 (제휴사 fail 페이지) */
	@PostMapping("/api/external/kakaopay/fail")
	public ResponseEntity<PaymentOrderResponse> failExternal(@RequestBody OrderIdRequest request) {
		PaymentOrder order = kakaopayService.fail(request.orderId());
		PaymentOrderResponse body = PaymentOrderResponse.from(order);

		ResponseEntity<PaymentOrderResponse> response = ResponseEntity.ok(body);
		return response;
	}
}
