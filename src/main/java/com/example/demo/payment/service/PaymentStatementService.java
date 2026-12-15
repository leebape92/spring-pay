package com.example.demo.payment.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.demo.payment.code.PaymentStep;
import com.example.demo.payment.domain.PaymentOrder;
import com.example.demo.payment.domain.PaymentStatement;
import com.example.demo.payment.repository.PaymentStatementRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * [책임] 결제 처리 이력(FIN_EPAY_STM) 기록 · 조회
 *
 * 각 결제 도메인 서비스가 준비/승인/취소/실패 단계를 실행할 때마다 호출합니다.
 * 주문(PaymentOrder)의 현재 값(tid, 승인번호, 금액 등)을 그 시점 그대로 복사해서 1행 INSERT 합니다.
 *
 * 승인/취소처럼 @Transactional 안에서 호출되면 주문 UPDATE 와 같은 트랜잭션으로 함께 커밋됩니다.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentStatementService {

	private final PaymentStatementRepository statementRepository;

	/**
	 * 성공 이력
	 *
	 * @param pgToken 카카오 pg_token / 토스 status (없으면 null)
	 */
	public PaymentStatement recordSuccess(PaymentOrder order, PaymentStep step, String pgToken) {
		String message = step.getLabel() + " 성공";
		PaymentStatement statement = record(order, step, PaymentStatement.RESULT_SUCCESS, message, pgToken);
		return statement;
	}

	/**
	 * 실패 이력
	 *
	 * @param message 실패 사유
	 */
	public PaymentStatement recordFail(PaymentOrder order, PaymentStep step, String pgToken, String message) {
		PaymentStatement statement = record(order, step, PaymentStatement.RESULT_FAIL, message, pgToken);
		return statement;
	}

	/** 주문의 처리 이력 (발생 순서) */
	public List<PaymentStatement> getStatements(String orderId) {
		List<PaymentStatement> statements = statementRepository.findByOrderIdOrderByStmSeqAsc(orderId);
		return statements;
	}

	private PaymentStatement record(PaymentOrder order, PaymentStep step, String resultCode, String message,
			String pgToken) {
		PaymentStatement statement = PaymentStatement.builder()
				.orderId(order.getOrderId())
				.payCompany(order.getPayMethod())
				.step(step)
				.channel(order.getChannel())
				.resultCode(resultCode)
				.resultMessage(message)
				.amount(order.getTotalAmount())
				.pgTid(order.getPgTid())
				.pgToken(pgToken)
				.approvalNo(order.getApprovalNo())
				.approvedAt(order.getApprovedAt())
				.maskedCardNo(order.getMaskedCardNo())
				.installmentMonths(order.getInstallmentMonths())
				.build();
		PaymentStatement saved = statementRepository.save(statement); // INSERT FIN_EPAY_STM

		log.info("[결제이력] orderId={}, 페이사={}, 단계={}, 결과={}, msg={}",
				order.getOrderId(), order.getPayMethod().getCode(), step.getCode(), resultCode, message);
		return saved;
	}
}
