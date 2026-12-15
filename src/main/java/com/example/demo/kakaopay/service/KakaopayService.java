package com.example.demo.kakaopay.service;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClientException;

import com.example.demo.common.PaymentException;
import com.example.demo.config.AppProperties;
import com.example.demo.kakaopay.client.KakaopayClient;
import com.example.demo.kakaopay.client.KakaopayProperties;
import com.example.demo.kakaopay.client.dto.KakaopayApproveRequest;
import com.example.demo.kakaopay.client.dto.KakaopayApproveResponse;
import com.example.demo.kakaopay.client.dto.KakaopayReadyRequest;
import com.example.demo.kakaopay.client.dto.KakaopayReadyResponse;
import com.example.demo.kakaopay.dto.KakaopayPaymentRequest;
import com.example.demo.kakaopay.dto.KakaopayPaymentResponse;
import com.example.demo.payment.code.ExternalPagePath;
import com.example.demo.payment.code.PayChannel;
import com.example.demo.payment.code.PayMethod;
import com.example.demo.payment.code.PaymentStep;
import com.example.demo.payment.domain.PaymentOrder;
import com.example.demo.payment.dto.OrderCreateCommand;
import com.example.demo.payment.service.PaymentOrderService;
import com.example.demo.payment.service.PaymentStatementService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * [책임] 카카오페이 결제 흐름 진행
 *
 * <pre>
 * [INTERNAL]
 * 1) ready   : 주문 생성 → 카카오 결제준비(approval_url = 우리 콜백) → 결제창 URL 반환
 * 2) 고객 인증 → 카카오가 우리 콜백(/kakaopay/{orderId}/approve?pg_token=) 호출
 * 3) approve : 우리 서버가 바로 승인
 *
 * [EXTERNAL]
 * 1) ready   : 주문 생성 → 카카오 결제준비(approval_url = 외부주소 + /approve/test.html) → 결제창 URL 반환
 * 2) 고객 인증 → 카카오가 제휴사 페이지(외부주소/approve/test.html?pg_token=) 호출
 * 3) 제휴사가 우리 승인 API(/api/external/kakaopay/approve)에 orderId + pg_token 전달 → approve
 * </pre>
 *
 * 단계(준비/승인/취소/실패)가 실행될 때마다 FIN_EPAY_STM 에 이력을 남깁니다.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class KakaopayService {

	private static final String INTERNAL_USER_ID = "cafe_user";

	private final PaymentOrderService paymentOrderService;
	private final PaymentStatementService paymentStatementService;
	private final KakaopayClient kakaopayClient;
	private final KakaopayProperties props;
	private final AppProperties appProperties;

	// =====================================================================
	// 1. 결제준비
	// =====================================================================
	public KakaopayPaymentResponse ready(PayChannel channel, KakaopayPaymentRequest request) {
		// 1-1. 주문 생성
		String userId = INTERNAL_USER_ID;
		if (channel == PayChannel.EXTERNAL) {
			userId = request.partnerCode();
		}
		OrderCreateCommand command = new OrderCreateCommand(channel, PayMethod.KAKAOPAY, request.menuId(),
				request.quantity(), userId, request.partnerCode(), request.partnerOrderNo(), request.externalUrl());
		PaymentOrder order = paymentOrderService.create(command);

		// 1-2. 결제창 이후 돌아올 주소 셋팅 (채널별)
		String approvalUrl;
		String cancelUrl;
		String failUrl;
		if (channel == PayChannel.EXTERNAL) {
			// 외부: 제휴사 페이지로 바로 돌아감 → 제휴사가 우리 승인 API 호출
			String externalUrl = order.getExternalUrl();
			approvalUrl = externalUrl + ExternalPagePath.APPROVE;
			cancelUrl = externalUrl + ExternalPagePath.CANCEL;
			failUrl = externalUrl + ExternalPagePath.FAIL;
		} else {
			// 내부: 우리 콜백으로 돌아옴 → 우리 서버가 바로 승인 (orderId 를 경로에 넣어 주문을 찾음)
			String callbackBase = appProperties.url("/kakaopay/" + order.getOrderId());
			approvalUrl = callbackBase + "/approve";
			cancelUrl = callbackBase + "/cancel";
			failUrl = callbackBase + "/fail";
		}

		// 1-3. 카카오 결제준비 요청
		KakaopayReadyRequest readyRequest = new KakaopayReadyRequest(
				props.cid(),
				order.getOrderId(),
				order.getUserId(),
				order.getItemName(),
				order.getQuantity(),
				order.getTotalAmount(),
				0,
				approvalUrl,
				cancelUrl,
				failUrl);

		KakaopayReadyResponse readyResponse;
		try {
			readyResponse = kakaopayClient.ready(readyRequest);
		} catch (PaymentException e) {
			failReady(order, e.getMessage());
			throw e;
		} catch (RestClientException e) {
			failReady(order, "카카오페이 통신 오류");
			throw new PaymentException("카카오페이 서버와 통신 중 오류가 발생했습니다.", e);
		}

		if (readyResponse == null || !StringUtils.hasText(readyResponse.tid())) {
			failReady(order, "카카오페이 결제준비 응답 오류");
			throw new PaymentException("카카오페이 결제준비 응답이 올바르지 않습니다.");
		}

		// 1-4. tid 보관 (승인 때 필요) → FIN_EPAY_ORD UPDATE + FIN_EPAY_STM(준비 성공)
		order.readyWith(readyResponse.tid());
		paymentOrderService.save(order);
		paymentStatementService.recordSuccess(order, PaymentStep.READY, null);
		log.info("[카카오페이 준비] orderId={}, channel={}, tid={}, approvalUrl={}",
				order.getOrderId(), channel, readyResponse.tid(), approvalUrl);

		KakaopayPaymentResponse response = new KakaopayPaymentResponse(order.getOrderId(), readyResponse.tid(),
				readyResponse.nextRedirectPcUrl());
		return response;
	}

	// =====================================================================
	// 2. 결제승인 (INTERNAL: 우리 콜백 / EXTERNAL: 제휴사가 승인 API 호출)
	// =====================================================================
	@Transactional
	public PaymentOrder approve(String orderId, String pgToken) {
		// SELECT ... FOR UPDATE : 새로고침 등으로 승인이 두 번 호출되면 두 번째는 대기 후 스킵
		PaymentOrder order = paymentOrderService.getOrderForUpdate(orderId);

		if (order.getPayMethod() != PayMethod.KAKAOPAY) {
			throw new PaymentException("카카오페이 주문이 아닙니다: " + orderId);
		}
		if (order.isReady()) {
			try {
				if (!StringUtils.hasText(pgToken)) {
					throw new PaymentException("카카오페이 승인 토큰(pg_token)이 없습니다.");
				}
				KakaopayApproveRequest approveRequest = new KakaopayApproveRequest(
						props.cid(),
						order.getPgTid(),
						order.getOrderId(),
						order.getUserId(),
						pgToken);
				KakaopayApproveResponse approveResponse = kakaopayClient.approve(approveRequest);

				validateAmount(order, approveResponse);
				LocalDateTime approvedAt = parseDateTime(approveResponse.approvedAt());
				order.approve(approveResponse.aid(), approvedAt);
				paymentOrderService.save(order);
				paymentStatementService.recordSuccess(order, PaymentStep.APPROVE, pgToken);
				log.info("[카카오페이 승인] orderId={}, aid={}", orderId, approveResponse.aid());
			} catch (PaymentException e) {
				failApprove(order, pgToken, e.getMessage());
				log.warn("[카카오페이 승인실패] orderId={}, reason={}", orderId, e.getMessage());
			} catch (RestClientException e) {
				failApprove(order, pgToken, "카카오페이 통신 오류");
				log.error("[카카오페이 통신오류] orderId={}", orderId, e);
			}
		} else {
			log.info("[카카오페이 승인 스킵] 이미 처리된 주문 orderId={}, status={}", orderId, order.getStatus());
		}
		return order;
	}

	// =====================================================================
	// 3. 결제취소 / 실패
	// =====================================================================
	@Transactional
	public PaymentOrder cancel(String orderId) {
		PaymentOrder order = paymentOrderService.getOrderForUpdate(orderId);
		if (order.isReady()) {
			String reason = "고객이 결제를 취소했습니다.";
			order.cancel(reason);
			paymentOrderService.save(order);
			paymentStatementService.recordSuccess(order, PaymentStep.CANCEL, null);
		}
		return order;
	}

	@Transactional
	public PaymentOrder fail(String orderId) {
		PaymentOrder order = paymentOrderService.getOrderForUpdate(orderId);
		if (order.isReady()) {
			String reason = "카카오페이 결제에 실패했습니다. (결제시간 초과 등)";
			order.fail(reason);
			paymentOrderService.save(order);
			paymentStatementService.recordFail(order, PaymentStep.FAIL, null, reason);
		}
		return order;
	}

	// =====================================================================
	// 내부
	// =====================================================================

	/** 결제준비 실패 → 주문 FAILED + 이력(준비 실패) */
	private void failReady(PaymentOrder order, String reason) {
		order.fail(reason);
		paymentOrderService.save(order);
		paymentStatementService.recordFail(order, PaymentStep.READY, null, reason);
	}

	/** 결제승인 실패 → 주문 FAILED + 이력(승인 실패) */
	private void failApprove(PaymentOrder order, String pgToken, String reason) {
		order.fail(reason);
		paymentOrderService.save(order);
		paymentStatementService.recordFail(order, PaymentStep.APPROVE, pgToken, reason);
	}

	/** 승인 금액 검증 (다르면 실패 처리 → 운영에서는 즉시 결제취소 API 호출 필요) */
	private void validateAmount(PaymentOrder order, KakaopayApproveResponse approveResponse) {
		Integer approvedTotal = null;
		if (approveResponse != null && approveResponse.amount() != null) {
			approvedTotal = approveResponse.amount().total();
		}
		if (approvedTotal == null || approvedTotal != order.getTotalAmount()) {
			throw new PaymentException("승인 금액 불일치 (주문: " + order.getTotalAmount() + ", 승인: " + approvedTotal + ")");
		}
	}

	/** 카카오 승인시각 예: 2026-12-15T10:20:30 */
	private LocalDateTime parseDateTime(String value) {
		LocalDateTime dateTime = null;
		if (value != null) {
			try {
				dateTime = LocalDateTime.parse(value);
			} catch (DateTimeParseException e) {
				log.warn("[카카오페이] 승인시각 파싱 실패: {}", value);
			}
		}
		return dateTime;
	}
}
