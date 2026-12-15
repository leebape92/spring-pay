package com.example.demo.payment.service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ThreadLocalRandom;

import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.example.demo.common.PaymentException;
import com.example.demo.config.AppProperties;
import com.example.demo.menu.domain.Menu;
import com.example.demo.menu.domain.MenuCatalog;
import com.example.demo.payment.code.PayChannel;
import com.example.demo.payment.domain.PaymentOrder;
import com.example.demo.payment.dto.OrderCreateCommand;
import com.example.demo.payment.repository.PaymentOrderRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * [책임] 결제 주문(FIN_EPAY_ORD) 생성 · 조회 · 저장
 *
 * 결제수단과 무관하게 "무엇을, 얼마에, 어느 채널에서" 주문했는지만 다룹니다.
 * PG 호출이나 승인 처리는 각 도메인 서비스(CardPaymentService, KakaopayService, TosspayService)의 책임입니다.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentOrderService {

	private static final int MAX_QUANTITY = 20;
	private static final DateTimeFormatter ORDER_ID_TIME = DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS");

	private final PaymentOrderRepository orderRepository;
	private final MenuCatalog menuCatalog;
	private final AppProperties appProperties;

	/**
	 * 주문 생성
	 * 금액은 화면 값이 아니라 메뉴판 단가 × 수량으로 서버가 계산합니다.
	 */
	public PaymentOrder create(OrderCreateCommand command) {
		Menu menu = menuCatalog.findById(command.menuId());
		validate(command, menu);

		PaymentOrder order = PaymentOrder.builder()
				.orderId(newOrderId())
				.channel(command.channel())
				.payMethod(command.payMethod())
				.menuId(menu.id())
				.itemName(menu.name())
				.unitPrice(menu.price())
				.quantity(command.quantity())
				.userId(command.userId())
				.partnerCode(command.partnerCode())
				.partnerOrderNo(command.partnerOrderNo())
				.externalUrl(command.externalUrl())
				.build();
		PaymentOrder savedOrder = orderRepository.save(order); // INSERT FIN_EPAY_ORD

		log.info("[주문 생성] orderId={}, channel={}, method={}, item={} x{}, amount={}",
				savedOrder.getOrderId(), savedOrder.getChannel(), savedOrder.getPayMethod(),
				savedOrder.getItemName(), savedOrder.getQuantity(), savedOrder.getTotalAmount());
		return savedOrder;
	}

	/** 단순 조회 (결과 화면, 조회 API) */
	public PaymentOrder getOrder(String orderId) {
		PaymentOrder order = null;
		if (orderId != null) {
			order = orderRepository.findById(orderId).orElse(null);
		}
		if (order == null) {
			throw new PaymentException("존재하지 않는 주문입니다: " + orderId);
		}
		return order;
	}

	/**
	 * 상태 변경용 조회 (SELECT ... FOR UPDATE)
	 * 승인/취소/실패 처리 시 동시 요청을 막기 위해 사용 → 호출하는 쪽에 @Transactional 필요
	 */
	public PaymentOrder getOrderForUpdate(String orderId) {
		PaymentOrder order = null;
		if (orderId != null) {
			order = orderRepository.findByIdForUpdate(orderId).orElse(null);
		}
		if (order == null) {
			throw new PaymentException("존재하지 않는 주문입니다: " + orderId);
		}
		return order;
	}

	/** 주문 상태 변경 저장 (UPDATE FIN_EPAY_ORD) */
	public PaymentOrder save(PaymentOrder order) {
		PaymentOrder savedOrder = orderRepository.save(order);
		return savedOrder;
	}

	private void validate(OrderCreateCommand command, Menu menu) {
		if (menu == null) {
			throw new PaymentException("존재하지 않는 메뉴입니다: " + command.menuId());
		}
		Integer quantity = command.quantity();
		if (quantity == null || quantity < 1 || quantity > MAX_QUANTITY) {
			throw new PaymentException("수량은 1~" + MAX_QUANTITY + "개까지 가능합니다.");
		}
		if (command.channel() == PayChannel.EXTERNAL) {
			if (!StringUtils.hasText(command.partnerCode()) || !StringUtils.hasText(command.partnerOrderNo())) {
				throw new PaymentException("제휴사 코드와 제휴사 주문번호는 필수입니다.");
			}
			// 외부주소: PG 결제창이 끝나면 고객을 이 주소 아래 페이지(/approve/test.html 등)로 돌려보냄
			if (!StringUtils.hasText(command.externalUrl())) {
				throw new PaymentException("외부 채널은 externalUrl(제휴사 주소)이 필수입니다.");
			}
			if (!appProperties.isAllowedExternalUrl(command.externalUrl())) {
				throw new PaymentException("허용되지 않은 externalUrl 입니다: " + command.externalUrl());
			}
		}
	}

	/** 주문번호: ORD + 시각(밀리초) + 랜덤3자리 → 토스페이 orderNo 중복 오류 방지 */
	private String newOrderId() {
		String time = LocalDateTime.now().format(ORDER_ID_TIME);
		String random = String.format("%03d", ThreadLocalRandom.current().nextInt(1000));
		String orderId = "ORD" + time + random;
		return orderId;
	}
}
