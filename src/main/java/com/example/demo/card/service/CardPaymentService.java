package com.example.demo.card.service;

import org.springframework.stereotype.Service;

import com.example.demo.card.client.VanClient;
import com.example.demo.card.client.dto.VanApproveRequest;
import com.example.demo.card.client.dto.VanApproveResponse;
import com.example.demo.card.dto.CardPaymentRequest;
import com.example.demo.card.dto.CardPaymentResponse;
import com.example.demo.common.PaymentException;
import com.example.demo.payment.code.PayChannel;
import com.example.demo.payment.code.PayMethod;
import com.example.demo.payment.code.PaymentStep;
import com.example.demo.payment.domain.PaymentOrder;
import com.example.demo.payment.dto.OrderCreateCommand;
import com.example.demo.payment.service.PaymentOrderService;
import com.example.demo.payment.service.PaymentReturnUrlResolver;
import com.example.demo.payment.service.PaymentStatementService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * [책임] 카드결제 흐름 진행
 *
 * <pre>
 * 1. 카드 정보 검증          CardPaymentValidator
 * 2. 주문 생성 (금액 확정)    PaymentOrderService
 * 3. 할부 가능 금액 검증      CardPaymentValidator
 * 4. VAN 승인               VanClient
 * 5. 주문 승인 처리 + 이력(FIN_EPAY_STM) → 이동 URL 결정
 * </pre>
 * 카드는 결제창 이동 없이 한 번의 요청으로 승인까지 끝나므로 이력은 "결제승인" 단계 1건만 남습니다.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CardPaymentService {

	private static final String INTERNAL_USER_ID = "cafe_user";

	private final CardPaymentValidator cardPaymentValidator;
	private final PaymentOrderService paymentOrderService;
	private final PaymentStatementService paymentStatementService;
	private final VanClient vanClient;
	private final PaymentReturnUrlResolver returnUrlResolver;

	public CardPaymentResponse pay(PayChannel channel, CardPaymentRequest request) {
		// 1. 카드 정보 검증
		cardPaymentValidator.validateCard(request);

		// 2. 주문 생성
		String userId = INTERNAL_USER_ID;
		if (channel == PayChannel.EXTERNAL) {
			userId = request.partnerCode();
		}
		OrderCreateCommand command = new OrderCreateCommand(channel, PayMethod.CARD, request.menuId(),
				request.quantity(), userId, request.partnerCode(), request.partnerOrderNo(), request.externalUrl());
		PaymentOrder order = paymentOrderService.create(command);

		try {
			// 3. 할부 가능 금액 검증
			cardPaymentValidator.validateInstallment(request.installment(), order.getTotalAmount());

			// 4. VAN 승인
			VanApproveRequest vanRequest = new VanApproveRequest(order.getOrderId(), request.cardCompany(),
					request.cardNumber(), request.cardExpiry(), request.cardPw(), order.getTotalAmount(),
					request.installment());
			VanApproveResponse vanResponse = vanClient.approve(vanRequest);
			if (!vanResponse.approved()) {
				throw new PaymentException("카드사 승인 거절: " + vanResponse.message());
			}

			// 5. 주문 승인 처리 → FIN_EPAY_ORD UPDATE + FIN_EPAY_STM(승인 성공)
			order.approveCard(vanResponse.approvalNo(), request.maskedCardNumber(), request.installment());
			paymentOrderService.save(order);
			paymentStatementService.recordSuccess(order, PaymentStep.APPROVE, null);
			log.info("[카드 승인완료] orderId={}, approvalNo={}", order.getOrderId(), order.getApprovalNo());
		} catch (PaymentException e) {
			// 승인 실패 → FIN_EPAY_ORD UPDATE + FIN_EPAY_STM(승인 실패)
			order.fail(e.getMessage());
			paymentOrderService.save(order);
			paymentStatementService.recordFail(order, PaymentStep.APPROVE, null, e.getMessage());
			throw e;
		}

		String redirectUrl = returnUrlResolver.resolve(order);
		CardPaymentResponse response = new CardPaymentResponse(order.getOrderId(), order.getApprovalNo(), redirectUrl);
		return response;
	}
}
