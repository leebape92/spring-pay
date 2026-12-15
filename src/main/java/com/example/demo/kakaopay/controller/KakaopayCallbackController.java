package com.example.demo.kakaopay.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.demo.kakaopay.service.KakaopayService;
import com.example.demo.payment.domain.PaymentOrder;
import com.example.demo.payment.service.PaymentReturnUrlResolver;

import lombok.RequiredArgsConstructor;

/**
 * [책임] [INTERNAL] 카카오페이 결제창 → 우리 서버로 돌아오는 브라우저 콜백 수신
 *
 * 콜백에서 서버가 바로 승인하고 결과 페이지로 redirect 합니다.
 * (pg_token 이 화면/JS 에 노출되지 않고, 새로고침해도 중복 승인되지 않음)
 * EXTERNAL 결제는 카카오가 제휴사 페이지로 돌려보내므로 여기로 오지 않습니다.
 */
@Controller
@RequiredArgsConstructor
public class KakaopayCallbackController {

	private final KakaopayService kakaopayService;
	private final PaymentReturnUrlResolver returnUrlResolver;

	/** approval_url : 카카오가 ?pg_token=xxx 를 붙여서 호출 */
	@GetMapping("/kakaopay/{orderId}/approve")
	public String approve(@PathVariable("orderId") String orderId,
			@RequestParam(value = "pg_token", required = false) String pgToken) {
		PaymentOrder order = kakaopayService.approve(orderId, pgToken);
		String redirectUrl = returnUrlResolver.resolve(order);

		String redirect = "redirect:" + redirectUrl;
		return redirect;
	}

	/** cancel_url : 고객이 결제창에서 취소 */
	@GetMapping("/kakaopay/{orderId}/cancel")
	public String cancel(@PathVariable("orderId") String orderId) {
		PaymentOrder order = kakaopayService.cancel(orderId);
		String redirectUrl = returnUrlResolver.resolve(order);

		String redirect = "redirect:" + redirectUrl;
		return redirect;
	}

	/** fail_url : 결제시간 초과 등 실패 */
	@GetMapping("/kakaopay/{orderId}/fail")
	public String fail(@PathVariable("orderId") String orderId) {
		PaymentOrder order = kakaopayService.fail(orderId);
		String redirectUrl = returnUrlResolver.resolve(order);

		String redirect = "redirect:" + redirectUrl;
		return redirect;
	}
}
