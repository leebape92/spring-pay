package com.example.demo.card.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.card.dto.CardPaymentRequest;
import com.example.demo.card.dto.CardPaymentResponse;
import com.example.demo.card.service.CardPaymentService;
import com.example.demo.payment.code.PayChannel;

import lombok.RequiredArgsConstructor;

/**
 * [책임] 카드결제 HTTP 요청 수신
 *
 * INTERNAL / EXTERNAL 은 URL 로 구분하고 서비스에는 PayChannel 코드로 넘깁니다.
 * (/api/external/** 경로에만 제휴사 인증을 걸 수 있도록 분리)
 */
@RestController
@RequiredArgsConstructor
public class CardPaymentController {

	private final CardPaymentService cardPaymentService;

	/** 자사 채널 */
	@PostMapping("/api/card/pay")
	public ResponseEntity<CardPaymentResponse> payInternal(@RequestBody CardPaymentRequest request) {
		CardPaymentResponse body = cardPaymentService.pay(PayChannel.INTERNAL, request);

		ResponseEntity<CardPaymentResponse> response = ResponseEntity.ok(body);
		return response;
	}

	/** 외부 제휴 채널 */
	@PostMapping("/api/external/card/pay")
	public ResponseEntity<CardPaymentResponse> payExternal(@RequestBody CardPaymentRequest request) {
		// TODO 운영: 제휴사 인증 헤더 검증
		CardPaymentResponse body = cardPaymentService.pay(PayChannel.EXTERNAL, request);

		ResponseEntity<CardPaymentResponse> response = ResponseEntity.ok(body);
		return response;
	}
}
