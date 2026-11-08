package com.example.demo.cardpay.service.impl;

import org.springframework.stereotype.Service;

import com.example.demo.cardpay.dto.CardPaymentProcessRequestDto;
import com.example.demo.cardpay.dto.CardPaymentProcessResponseDto;
import com.example.demo.cardpay.service.CardService;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j;
import lombok.extern.log4j.Log4j2;

@Service
@RequiredArgsConstructor
@Log4j2
public class CardServiceImpl implements CardService {
	
	@Override
	public CardPaymentProcessResponseDto processCardPayment(CardPaymentProcessRequestDto cardPaymentsRequestDto) {
		log.info("cardPaymentsRequestDto:::{}",cardPaymentsRequestDto);
		//1. 필수값체크
		//	- 보험료수납대기 영수번호 존재여부 확인
		//	- 카드빈번호 확인
		//	- 입금금액 0 또는 마이너스금액 확인
		//	
		
		//2. 밴사통신 -> 승인번호채번
		//processVanApproveCard(VanApproveDto)
		//	- 법인카드 여부 확인
		//	- 카드가맹점 조회
		//	- 카드 직라인/VAN사 확인
		
		//3. 카드원장 채번 및 카드원장 데이터 생성
		
		
		return null;
	}
}
