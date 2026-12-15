package com.example.demo.payment.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.demo.payment.domain.PaymentOrder;

import jakarta.persistence.LockModeType;

/**
 * FIN_EPAY_ORD 저장소 (Spring Data JPA)
 * save / findById 등 기본 메서드는 JpaRepository 가 제공합니다.
 */
public interface PaymentOrderRepository extends JpaRepository<PaymentOrder, String> {

	/**
	 * 승인/취소처럼 상태를 바꿀 때 사용: SELECT ... FOR UPDATE
	 * 같은 주문에 승인 요청이 동시에 두 번 들어와도(새로고침 등) 두 번째 요청은
	 * 첫 번째 트랜잭션이 끝날 때까지 기다렸다가 바뀐 상태(APPROVED)를 보고 건너뜁니다.
	 * 반드시 @Transactional 안에서 호출해야 합니다.
	 */
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("select o from PaymentOrder o where o.orderId = :orderId")
	Optional<PaymentOrder> findByIdForUpdate(@Param("orderId") String orderId);
}
