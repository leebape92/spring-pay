package com.example.demo.card.service;

import java.time.YearMonth;
import java.util.Set;

import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import com.example.demo.card.code.CardCompany;
import com.example.demo.card.dto.CardPaymentRequest;
import com.example.demo.common.PaymentException;

/**
 * [책임] 카드 입력값 검증
 */
@Component
public class CardPaymentValidator {

	private static final Set<Integer> ALLOWED_INSTALLMENTS = Set.of(0, 2, 3, 6, 12);
	/** 할부는 5만원 이상부터 가능 (국내 카드 규정) */
	private static final int INSTALLMENT_MIN_AMOUNT = 50_000;

	/** 카드 정보 형식 검증 (주문 생성 전) */
	public void validateCard(CardPaymentRequest request) {
		if (CardCompany.fromCode(request.cardCompany()) == null) {
			throw new PaymentException("카드사를 선택해 주세요.");
		}
		if (request.cardNumber() == null || !request.cardNumber().matches("\\d{16}")) {
			throw new PaymentException("카드번호는 숫자 16자리로 입력해 주세요.");
		}
		validateExpiry(request.cardExpiry());
		if (!StringUtils.hasText(request.cardHolderName())) {
			throw new PaymentException("카드 소유자 이름을 입력해 주세요.");
		}
		if (request.cardPw() == null || !request.cardPw().matches("\\d{2}")) {
			throw new PaymentException("카드 비밀번호 앞 2자리를 입력해 주세요.");
		}
		if (!ALLOWED_INSTALLMENTS.contains(request.installment())) {
			throw new PaymentException("지원하지 않는 할부개월입니다.");
		}
	}

	/** 할부 가능 금액 검증 (주문 금액이 정해진 뒤) */
	public void validateInstallment(int installmentMonths, int totalAmount) {
		if (installmentMonths > 0 && totalAmount < INSTALLMENT_MIN_AMOUNT) {
			throw new PaymentException("할부는 50,000원 이상 결제 시에만 가능합니다.");
		}
	}

	private void validateExpiry(String expiry) {
		if (expiry == null || !expiry.matches("(0[1-9]|1[0-2])/\\d{2}")) {
			throw new PaymentException("유효기간은 MM/YY 형식으로 입력해 주세요.");
		}
		int month = Integer.parseInt(expiry.substring(0, 2));
		int year = 2000 + Integer.parseInt(expiry.substring(3, 5));
		if (YearMonth.of(year, month).isBefore(YearMonth.now())) {
			throw new PaymentException("유효기간이 지난 카드입니다.");
		}
	}
}
