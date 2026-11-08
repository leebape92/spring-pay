package com.example.demo.cardpay.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.cardpay.dto.CardPaymentProcessRequestDto;
import com.example.demo.cardpay.dto.CardPaymentProcessResponseDto;
import com.example.demo.cardpay.service.CardService;
import com.example.demo.cardpay.service.impl.CardServiceImpl;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@RestController
@RequestMapping("/card")
public class CardController {
	
	private final CardService cardService;
	
	@PostMapping("/payment/process")
	public ResponseEntity<CardPaymentProcessResponseDto> processCardPayment(@RequestBody CardPaymentProcessRequestDto cardPaymentsRequestDto) {
		CardPaymentProcessResponseDto cardPaymentProcessResponseDto = cardService.processCardPayment(cardPaymentsRequestDto);
		return ResponseEntity.ok().build();
	}
    
}
