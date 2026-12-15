package com.example.demo.payment.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.demo.payment.domain.PaymentOrder;
import com.example.demo.payment.domain.PaymentStatement;
import com.example.demo.payment.service.PaymentOrderService;
import com.example.demo.payment.service.PaymentStatementService;

import lombok.RequiredArgsConstructor;

/**
 * [책임] 결제 결과 화면 (결제수단 공통)
 * 주문(FIN_EPAY_ORD) + 처리 이력(FIN_EPAY_STM)을 함께 보여줍니다.
 */
@Controller
@RequiredArgsConstructor
public class PaymentResultController {

	private final PaymentOrderService paymentOrderService;
	private final PaymentStatementService paymentStatementService;

	@GetMapping("/payment/result")
	public String result(@RequestParam("orderId") String orderId, Model model) {
		PaymentOrder order = paymentOrderService.getOrder(orderId);
		List<PaymentStatement> statements = paymentStatementService.getStatements(orderId);
		model.addAttribute("order", order);
		model.addAttribute("statements", statements);

		String viewName = "payment/result";
		return viewName;
	}
}
