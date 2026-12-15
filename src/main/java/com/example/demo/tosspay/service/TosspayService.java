package com.example.demo.tosspay.service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClientException;

import com.example.demo.common.PaymentException;
import com.example.demo.config.AppProperties;
import com.example.demo.payment.code.ExternalPagePath;
import com.example.demo.payment.code.PayChannel;
import com.example.demo.payment.code.PayMethod;
import com.example.demo.payment.code.PaymentStep;
import com.example.demo.payment.domain.PaymentOrder;
import com.example.demo.payment.dto.OrderCreateCommand;
import com.example.demo.payment.service.PaymentOrderService;
import com.example.demo.payment.service.PaymentStatementService;
import com.example.demo.tosspay.client.TosspayClient;
import com.example.demo.tosspay.client.TosspayProperties;
import com.example.demo.tosspay.client.dto.TosspayCreateRequest;
import com.example.demo.tosspay.client.dto.TosspayCreateResponse;
import com.example.demo.tosspay.client.dto.TosspayExecuteRequest;
import com.example.demo.tosspay.client.dto.TosspayExecuteResponse;
import com.example.demo.tosspay.dto.TosspayPaymentRequest;
import com.example.demo.tosspay.dto.TosspayPaymentResponse;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * [책임] 토스페이 결제 흐름 진행
 *
 * <pre>
 * [INTERNAL]
 * 1) ready   : 주문 생성 → 토스 결제생성(retUrl = 우리 콜백) → 결제창 URL 반환
 * 2) 고객 인증 → 토스가 우리 콜백(/tosspay/{orderId}/approve?status=PAY_APPROVED&orderNo=) 호출
 * 3) approve : 우리 서버가 바로 승인(execute)
 *
 * [EXTERNAL]
 * 1) ready   : 주문 생성 → 토스 결제생성(retUrl = 외부주소 + /approve/test.html) → 결제창 URL 반환
 * 2) 고객 인증 → 토스가 제휴사 페이지(외부주소/approve/test.html?status=&orderNo=) 호출
 * 3) 제휴사가 우리 승인 API(/api/external/tosspay/approve)에 orderId + status 전달 → approve
 * </pre>
 *
 * 단계(준비/승인/취소)가 실행될 때마다 FIN_EPAY_STM 에 이력을 남깁니다.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TosspayService {

	private static final String INTERNAL_USER_ID = "cafe_user";
	private static final int SUCCESS_CODE = 0;
	/** retUrl 로 넘어오는 status 중 승인 진행 가능한 값 */
	private static final Set<String> APPROVABLE_STATUS = Set.of("PAY_APPROVED", "PAY_COMPLETE");
	private static final DateTimeFormatter APPROVAL_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

	private final PaymentOrderService paymentOrderService;
	private final PaymentStatementService paymentStatementService;
	private final TosspayClient tosspayClient;
	private final TosspayProperties props;
	private final AppProperties appProperties;

	// =====================================================================
	// 1. 결제생성
	// =====================================================================
	public TosspayPaymentResponse ready(PayChannel channel, TosspayPaymentRequest request) {
		// 1-1. 주문 생성
		String userId = INTERNAL_USER_ID;
		if (channel == PayChannel.EXTERNAL) {
			userId = request.partnerCode();
		}
		OrderCreateCommand command = new OrderCreateCommand(channel, PayMethod.TOSSPAY, request.menuId(),
				request.quantity(), userId, request.partnerCode(), request.partnerOrderNo(), request.externalUrl());
		PaymentOrder order = paymentOrderService.create(command);

		// 1-2. 결제창 이후 돌아올 주소 셋팅 (채널별)
		String retUrl;
		String retCancelUrl;
		if (channel == PayChannel.EXTERNAL) {
			// 외부: 제휴사 페이지로 바로 돌아감 → 제휴사가 우리 승인 API 호출
			String externalUrl = order.getExternalUrl();
			retUrl = externalUrl + ExternalPagePath.APPROVE;
			retCancelUrl = externalUrl + ExternalPagePath.CANCEL;
		} else {
			// 내부: 우리 콜백으로 돌아옴 → 우리 서버가 바로 승인
			String callbackBase = appProperties.url("/tosspay/" + order.getOrderId());
			retUrl = callbackBase + "/approve";
			retCancelUrl = callbackBase + "/cancel";
		}

		// 1-3. 토스 결제생성 요청
		String productDesc = order.getItemName();
		if (order.getQuantity() > 1) {
			productDesc = productDesc + " x" + order.getQuantity();
		}
		TosspayCreateRequest createRequest = new TosspayCreateRequest(
				//props.apiKey(),
				"",
				order.getOrderId(),
				order.getTotalAmount(),
				0,
				productDesc,
				retUrl,
				retCancelUrl,
				null,
				false,
				"V2");

		TosspayCreateResponse createResponse;
		try {
			createResponse = tosspayClient.create(createRequest);
		} catch (PaymentException e) {
			failReady(order, e.getMessage());
			throw e;
		} catch (RestClientException e) {
			failReady(order, "토스페이 통신 오류");
			throw new PaymentException("토스페이 서버와 통신 중 오류가 발생했습니다.", e);
		}

		// 토스는 실패해도 HTTP 200 → code 로 판단
		if (createResponse == null || createResponse.code() == null || createResponse.code() != SUCCESS_CODE) {
			String msg = "응답 없음";
			if (createResponse != null) {
				msg = createResponse.msg();
			}
			failReady(order, "토스페이 결제생성 실패: " + msg);
			throw new PaymentException("토스페이 결제생성 실패: " + msg);
		}

		// 1-4. payToken 보관 (승인 때 필요) → FIN_EPAY_ORD UPDATE + FIN_EPAY_STM(준비 성공)
		order.readyWith(createResponse.payToken());
		paymentOrderService.save(order);
		paymentStatementService.recordSuccess(order, PaymentStep.READY, null);
		log.info("[토스페이 생성] orderId={}, channel={}, payToken={}, retUrl={}",
				order.getOrderId(), channel, createResponse.payToken(), retUrl);

		TosspayPaymentResponse response = new TosspayPaymentResponse(order.getOrderId(), createResponse.payToken(),
				createResponse.checkoutPage());
		return response;
	}

	// =====================================================================
	// 2. 결제승인 (INTERNAL: 우리 콜백 / EXTERNAL: 제휴사가 승인 API 호출)
	// =====================================================================
	@Transactional
	public PaymentOrder approve(String orderId, String status, String orderNo) {
		// SELECT ... FOR UPDATE : 새로고침 등으로 승인이 두 번 호출되면 두 번째는 대기 후 스킵
		PaymentOrder order = paymentOrderService.getOrderForUpdate(orderId);

		if (order.getPayMethod() != PayMethod.TOSSPAY) {
			throw new PaymentException("토스페이 주문이 아닙니다: " + orderId);
		}
		if (order.isReady()) {
			try {
				validateCallback(order, status, orderNo);

				TosspayExecuteRequest executeRequest = new TosspayExecuteRequest(props.apiKey(),
						order.getPgTid(), order.getOrderId());
				TosspayExecuteResponse executeResponse = tosspayClient.execute(executeRequest);

				validateExecuteResponse(order, executeResponse);
				LocalDateTime approvedAt = parseDateTime(executeResponse.approvalTime());
				order.approve(executeResponse.transactionId(), approvedAt);
				paymentOrderService.save(order);
				paymentStatementService.recordSuccess(order, PaymentStep.APPROVE, status);
				log.info("[토스페이 승인] orderId={}, transactionId={}", orderId, executeResponse.transactionId());
			} catch (PaymentException e) {
				failApprove(order, status, e.getMessage());
				log.warn("[토스페이 승인실패] orderId={}, reason={}", orderId, e.getMessage());
			} catch (RestClientException e) {
				failApprove(order, status, "토스페이 통신 오류");
				log.error("[토스페이 통신오류] orderId={}", orderId, e);
			}
		} else {
			log.info("[토스페이 승인 스킵] 이미 처리된 주문 orderId={}, status={}", orderId, order.getStatus());
		}
		return order;
	}

	// =====================================================================
	// 3. 결제취소
	// =====================================================================
	@Transactional
	public PaymentOrder cancel(String orderId) {
		PaymentOrder order = paymentOrderService.getOrderForUpdate(orderId);
		if (order.isReady()) {
			order.cancel("고객이 결제를 취소했습니다.");
			paymentOrderService.save(order);
			paymentStatementService.recordSuccess(order, PaymentStep.CANCEL, null);
		}
		return order;
	}

	// =====================================================================
	// 내부
	// =====================================================================

	/** 결제생성 실패 → 주문 FAILED + 이력(준비 실패) */
	private void failReady(PaymentOrder order, String reason) {
		order.fail(reason);
		paymentOrderService.save(order);
		paymentStatementService.recordFail(order, PaymentStep.READY, null, reason);
	}

	/** 결제승인 실패 → 주문 FAILED + 이력(승인 실패) */
	private void failApprove(PaymentOrder order, String status, String reason) {
		order.fail(reason);
		paymentOrderService.save(order);
		paymentStatementService.recordFail(order, PaymentStep.APPROVE, status, reason);
	}

	/** retUrl 파라미터 검증 */
	private void validateCallback(PaymentOrder order, String status, String orderNo) {
		if (StringUtils.hasText(status) && !APPROVABLE_STATUS.contains(status)) {
			throw new PaymentException("토스페이 인증 미완료 상태입니다: " + status);
		}
		if (StringUtils.hasText(orderNo) && !orderNo.equals(order.getOrderId())) {
			throw new PaymentException("주문번호가 일치하지 않습니다.");
		}
	}

	/** 승인 응답 검증 (code, 금액) */
	private void validateExecuteResponse(PaymentOrder order, TosspayExecuteResponse executeResponse) {
		if (executeResponse == null || executeResponse.code() == null || executeResponse.code() != SUCCESS_CODE) {
			String msg = "응답 없음";
			if (executeResponse != null) {
				msg = executeResponse.msg();
			}
			throw new PaymentException("토스페이 승인 실패: " + msg);
		}
		Long approvedAmount = executeResponse.amount();
		if (approvedAmount != null && approvedAmount != order.getTotalAmount()) {
			throw new PaymentException("승인 금액 불일치 (주문: " + order.getTotalAmount() + ", 승인: " + approvedAmount + ")");
		}
	}

	/** 토스 승인시각 예: 2026-12-15 10:20:30 */
	private LocalDateTime parseDateTime(String value) {
		LocalDateTime dateTime = null;
		if (value != null) {
			try {
				dateTime = LocalDateTime.parse(value, APPROVAL_TIME);
			} catch (DateTimeParseException e) {
				log.warn("[토스페이] 승인시각 파싱 실패: {}", value);
			}
		}
		return dateTime;
	}
}
