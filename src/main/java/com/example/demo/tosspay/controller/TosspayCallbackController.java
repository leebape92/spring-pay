package com.example.demo.tosspay.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.demo.payment.domain.PaymentOrder;
import com.example.demo.payment.service.PaymentReturnUrlResolver;
import com.example.demo.tosspay.service.TosspayService;

import lombok.RequiredArgsConstructor;

/**
 * [책임] [INTERNAL] 토스페이 결제창 → 우리 서버로 돌아오는 브라우저 콜백 수신
 * EXTERNAL 결제는 토스가 제휴사 페이지로 돌려보내므로 여기로 오지 않습니다.
 */
@Controller
@RequiredArgsConstructor
public class TosspayCallbackController {

	private final TosspayService tosspayService;
	private final PaymentReturnUrlResolver returnUrlResolver;

	/** retUrl : 토스가 ?status=PAY_APPROVED&orderNo=...&payMethod=... 를 붙여서 호출 */
	@GetMapping("/tosspay/{orderId}/approve")
	public String approve(@PathVariable("orderId") String orderId,
			@RequestParam(value = "status", required = false) String status,
			@RequestParam(value = "orderNo", required = false) String orderNo) {
		PaymentOrder order = tosspayService.approve(orderId, status, orderNo);
		String redirectUrl = returnUrlResolver.resolve(order);

		String redirect = "redirect:" + redirectUrl;
		return redirect;
	}

	/** retCancelUrl : 고객이 결제창에서 취소 */
	@GetMapping("/tosspay/{orderId}/cancel")
	public String cancel(@PathVariable("orderId") String orderId) {
		PaymentOrder order = tosspayService.cancel(orderId);
		String redirectUrl = returnUrlResolver.resolve(order);

		String redirect = "redirect:" + redirectUrl;
		return redirect;
	}
}
