package com.example.demo.card.client;

import java.time.LocalDateTime;
import java.util.concurrent.ThreadLocalRandom;

import org.springframework.stereotype.Component;

import com.example.demo.card.client.dto.VanApproveRequest;
import com.example.demo.card.client.dto.VanApproveResponse;

import lombok.extern.slf4j.Slf4j;

/**
 * [책임] VAN 사와의 승인 통신 (현재는 Mock)
 *
 * 실제 VAN 연동 시 이 클래스 안만 바꾸면 됩니다. (전문 생성, 소켓/HTTP 통신, 응답 파싱)
 * Mock 규칙: 카드번호 끝 4자리가 0000 이면 "51 한도초과" 거절, 그 외는 정상 승인
 */
@Slf4j
@Component
public class VanClient {

	private static final String DECLINE_CARD_SUFFIX = "0000";

	public VanApproveResponse approve(VanApproveRequest request) {
		log.info("[VAN 승인요청] {}", request);

		VanApproveResponse response;
		if (request.cardNumber().endsWith(DECLINE_CARD_SUFFIX)) {
			response = new VanApproveResponse(false, "51", "한도초과 (테스트 거절 카드)", null, null);
		} else {
			String approvalNo = String.format("%08d", ThreadLocalRandom.current().nextInt(100_000_000));
			response = new VanApproveResponse(true, "00", "정상승인", approvalNo, LocalDateTime.now());
		}

		log.info("[VAN 승인응답] orderId={}, code={}, approvalNo={}",
				request.orderId(), response.responseCode(), response.approvalNo());
		return response;
	}
}
