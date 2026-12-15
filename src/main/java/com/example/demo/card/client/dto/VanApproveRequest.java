package com.example.demo.card.client.dto;

/**
 * VAN 승인 요청 전문 (Mock)
 */
public record VanApproveRequest(
		String orderId,
		String cardCompany,
		String cardNumber,
		String cardExpiry,
		String cardPw,
		int amount,
		int installmentMonths) {

	@Override
	public String toString() {
		String last4 = "****";
		if (cardNumber != null && cardNumber.length() >= 4) {
			last4 = cardNumber.substring(cardNumber.length() - 4);
		}
		String text = "VanApproveRequest[orderId=" + orderId + ", cardCompany=" + cardCompany
				+ ", card=****" + last4 + ", amount=" + amount + ", installment=" + installmentMonths + "]";
		return text;
	}
}
