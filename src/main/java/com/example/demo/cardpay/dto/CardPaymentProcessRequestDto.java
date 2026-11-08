package com.example.demo.cardpay.dto;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CardPaymentProcessRequestDto {
	
	private String productId;         
    private BigDecimal crdApAmt; //카드승인금액
    private String cardCompany;     
    private String cardNumber;      
    private String cardExpiry;      
    private String cardHolderName;  
    private String cardPw;          
    private int installmentMonths;
	
}
