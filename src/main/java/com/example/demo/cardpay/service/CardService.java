package com.example.demo.cardpay.service;

import com.example.demo.cardpay.dto.CardPaymentProcessRequestDto;
import com.example.demo.cardpay.dto.CardPaymentProcessResponseDto;

public interface CardService {

	CardPaymentProcessResponseDto processCardPayment(CardPaymentProcessRequestDto cardPaymentsRequestDto);
	
	
}
