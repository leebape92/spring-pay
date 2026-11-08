package com.example.demo.tosspay.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TosspayApproveRequest {
	private String paymentKey;
    private String orderId;
    private String amount;
}
