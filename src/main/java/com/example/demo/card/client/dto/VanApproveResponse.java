package com.example.demo.card.client.dto;

import java.time.LocalDateTime;

/**
 * VAN 승인 응답 전문 (Mock)
 *
 * @param responseCode "00" 정상승인, 그 외 거절
 */
public record VanApproveResponse(
		boolean approved,
		String responseCode,
		String message,
		String approvalNo,
		LocalDateTime approvedAt) {
}
