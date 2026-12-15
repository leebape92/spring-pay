package com.example.demo.payment.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.payment.domain.PaymentStatement;

/**
 * FIN_EPAY_STM 저장소 (Spring Data JPA)
 */
public interface PaymentStatementRepository extends JpaRepository<PaymentStatement, Long> {

	/** 주문의 처리 이력을 발생 순서대로 조회 */
	List<PaymentStatement> findByOrderIdOrderByStmSeqAsc(String orderId);
}
