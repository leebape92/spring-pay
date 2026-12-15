package com.example.demo.payment.domain;

import java.time.LocalDateTime;

import com.example.demo.payment.code.PayChannel;
import com.example.demo.payment.code.PayMethod;
import com.example.demo.payment.code.PaymentStatus;
import com.example.demo.payment.code.converter.PayChannelConverter;
import com.example.demo.payment.code.converter.PayMethodConverter;
import com.example.demo.payment.code.converter.PaymentStatusConverter;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 전자결제 주문 (FIN_EPAY_ORD) - 주문 1건의 "현재 상태"
 *
 * 단계별로 무슨 일이 있었는지(준비/승인/취소/실패)는 PaymentStatement(FIN_EPAY_STM)에 쌓습니다.
 * 코드값 컬럼(채널, 결제수단, 상태)은 Converter 로 enum ↔ 코드값(I/E, 01/02/03, 10/20/30/90) 변환합니다.
 */
@Getter
@Entity
@Table(name = "FIN_EPAY_ORD")
@NoArgsConstructor(access = AccessLevel.PROTECTED) // JPA 용 기본 생성자
public class PaymentOrder {

	// ---- 주문 정보 (생성 시 고정) ----
	@Id
	@Column(name = "ORD_ID")
	private String orderId;

	@Convert(converter = PayChannelConverter.class)
	@Column(name = "CHNL_CD")
	private PayChannel channel;

	@Convert(converter = PayMethodConverter.class)
	@Column(name = "PAY_MTHD_CD")
	private PayMethod payMethod;

	@Column(name = "MENU_ID")
	private String menuId;

	@Column(name = "ITEM_NM")
	private String itemName;

	@Column(name = "UNIT_PRC")
	private int unitPrice;

	@Column(name = "ORD_QTY")
	private int quantity;

	@Column(name = "TOT_AMT")
	private int totalAmount;

	@Column(name = "USER_ID")
	private String userId;

	// ---- 외부 채널 전용 ----
	@Column(name = "PTNR_CD")
	private String partnerCode;

	@Column(name = "PTNR_ORD_NO")
	private String partnerOrderNo;

	@Column(name = "EXT_URL")
	private String externalUrl;

	// ---- 결제 진행 정보 (상태 변경) ----
	@Convert(converter = PaymentStatusConverter.class)
	@Column(name = "STAT_CD")
	private PaymentStatus status;

	/** PG 거래키: 카카오페이 tid / 토스페이 payToken */
	@Column(name = "PG_TID")
	private String pgTid;

	/** 승인번호: 카카오페이 aid / 토스페이 transactionId / 카드 승인번호 */
	@Column(name = "APRV_NO")
	private String approvalNo;

	@Column(name = "APRV_DTM")
	private LocalDateTime approvedAt;

	@Column(name = "FAIL_RSN")
	private String failReason;

	@Column(name = "MASK_CARD_NO")
	private String maskedCardNo;

	@Column(name = "INSTL_MM")
	private Integer installmentMonths;

	@Column(name = "REG_DTM")
	private LocalDateTime createdAt;

	@Column(name = "UPD_DTM")
	private LocalDateTime updatedAt;

	@Builder
	private PaymentOrder(String orderId, PayChannel channel, PayMethod payMethod, String menuId, String itemName,
			int unitPrice, int quantity, String userId, String partnerCode, String partnerOrderNo, String externalUrl) {
		this.orderId = orderId;
		this.channel = channel;
		this.payMethod = payMethod;
		this.menuId = menuId;
		this.itemName = itemName;
		this.unitPrice = unitPrice;
		this.quantity = quantity;
		this.totalAmount = unitPrice * quantity;
		this.userId = userId;
		this.partnerCode = partnerCode;
		this.partnerOrderNo = partnerOrderNo;
		this.externalUrl = externalUrl;
		this.status = PaymentStatus.READY;
	}

	@PrePersist
	void onInsert() {
		LocalDateTime now = LocalDateTime.now();
		this.createdAt = now;
		this.updatedAt = now;
	}

	@PreUpdate
	void onUpdate() {
		this.updatedAt = LocalDateTime.now();
	}

	/** PG 결제준비 완료 → 거래키 보관 */
	public void readyWith(String pgTid) {
		this.pgTid = pgTid;
	}

	public void approve(String approvalNo, LocalDateTime approvedAt) {
		this.status = PaymentStatus.APPROVED;
		this.approvalNo = approvalNo;
		this.approvedAt = approvedAt != null ? approvedAt : LocalDateTime.now();
		this.failReason = null;
	}

	public void approveCard(String approvalNo, String maskedCardNo, int installmentMonths) {
		approve(approvalNo, LocalDateTime.now());
		this.maskedCardNo = maskedCardNo;
		this.installmentMonths = installmentMonths;
	}

	public void cancel(String reason) {
		this.status = PaymentStatus.CANCELED;
		this.failReason = reason;
	}

	public void fail(String reason) {
		this.status = PaymentStatus.FAILED;
		this.failReason = reason;
	}

	public boolean isReady() {
		boolean ready = status == PaymentStatus.READY;
		return ready;
	}
}
