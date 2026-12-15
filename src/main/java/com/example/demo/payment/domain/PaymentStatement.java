package com.example.demo.payment.domain;

import java.time.LocalDateTime;

import com.example.demo.payment.code.PayChannel;
import com.example.demo.payment.code.PayMethod;
import com.example.demo.payment.code.PaymentStep;
import com.example.demo.payment.code.converter.PayChannelConverter;
import com.example.demo.payment.code.converter.PayMethodConverter;
import com.example.demo.payment.code.converter.PaymentStepConverter;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 전자결제 처리 이력 (FIN_EPAY_STM)
 *
 * 결제준비 · 승인 · 취소 · 실패 단계가 실행될 때마다 1행씩 쌓습니다. (수정하지 않고 추가만)
 * 페이사별로 받은 tid, pg_token, 승인번호 등을 그 시점 그대로 남겨서
 * 나중에 "언제, 어느 페이사와, 어떤 값으로, 성공/실패했는지" 추적할 수 있게 합니다.
 */
@Getter
@Entity
@Table(name = "FIN_EPAY_STM")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PaymentStatement {

	/** 처리결과 코드 */
	public static final String RESULT_SUCCESS = "S";
	public static final String RESULT_FAIL = "F";

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "STM_SEQ")
	private Long stmSeq;

	@Column(name = "ORD_ID")
	private String orderId;

	/** 페이사코드 (01:카드(VAN), 02:카카오페이, 03:토스페이) */
	@Convert(converter = PayMethodConverter.class)
	@Column(name = "PAY_CO_CD")
	private PayMethod payCompany;

	@Convert(converter = PaymentStepConverter.class)
	@Column(name = "STEP_CD")
	private PaymentStep step;

	@Convert(converter = PayChannelConverter.class)
	@Column(name = "CHNL_CD")
	private PayChannel channel;

	/** S:성공, F:실패 */
	@Column(name = "RSLT_CD")
	private String resultCode;

	@Column(name = "RSLT_MSG")
	private String resultMessage;

	@Column(name = "TRX_AMT")
	private int amount;

	/** 카카오 tid / 토스 payToken */
	@Column(name = "PG_TID")
	private String pgTid;

	/** 카카오 pg_token / 토스 status */
	@Column(name = "PG_TOKEN")
	private String pgToken;

	/** 카카오 aid / 토스 transactionId / VAN 승인번호 */
	@Column(name = "APRV_NO")
	private String approvalNo;

	@Column(name = "APRV_DTM")
	private LocalDateTime approvedAt;

	@Column(name = "MASK_CARD_NO")
	private String maskedCardNo;

	@Column(name = "INSTL_MM")
	private Integer installmentMonths;

	@Column(name = "REG_DTM")
	private LocalDateTime createdAt;

	@Builder
	private PaymentStatement(String orderId, PayMethod payCompany, PaymentStep step, PayChannel channel,
			String resultCode, String resultMessage, int amount, String pgTid, String pgToken, String approvalNo,
			LocalDateTime approvedAt, String maskedCardNo, Integer installmentMonths) {
		this.orderId = orderId;
		this.payCompany = payCompany;
		this.step = step;
		this.channel = channel;
		this.resultCode = resultCode;
		this.resultMessage = resultMessage;
		this.amount = amount;
		this.pgTid = pgTid;
		this.pgToken = pgToken;
		this.approvalNo = approvalNo;
		this.approvedAt = approvedAt;
		this.maskedCardNo = maskedCardNo;
		this.installmentMonths = installmentMonths;
	}

	@PrePersist
	void onInsert() {
		this.createdAt = LocalDateTime.now();
	}

	public boolean isSuccess() {
		boolean success = RESULT_SUCCESS.equals(resultCode);
		return success;
	}
}
