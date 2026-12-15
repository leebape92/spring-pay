package com.example.demo.kakaopay.client;

import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import com.example.demo.common.PaymentException;
import com.example.demo.kakaopay.client.dto.KakaopayApproveRequest;
import com.example.demo.kakaopay.client.dto.KakaopayApproveResponse;
import com.example.demo.kakaopay.client.dto.KakaopayReadyRequest;
import com.example.demo.kakaopay.client.dto.KakaopayReadyResponse;

import lombok.RequiredArgsConstructor;

/**
 * [책임] 카카오페이 서버와의 HTTP 통신만 담당
 * (어떤 값을 보낼지, 응답을 어떻게 처리할지는 KakaopayService 가 결정)
 */
@Component
@RequiredArgsConstructor
public class KakaopayClient {

	private static final String READY_PATH = "/online/v1/payment/ready";
	private static final String APPROVE_PATH = "/online/v1/payment/approve";

	private final RestClient restClient;
	private final KakaopayProperties props;

	/** 결제준비 */
	public KakaopayReadyResponse ready(KakaopayReadyRequest request) {
		KakaopayReadyResponse response;
		try {
			response = restClient.post()
					.uri(props.baseUrl() + READY_PATH)
					.header("Authorization", "SECRET_KEY " + props.secretKey())
					.contentType(MediaType.APPLICATION_JSON)
					.body(request)
					.retrieve()
					.body(KakaopayReadyResponse.class);
		} catch (RestClientResponseException e) {
			throw new PaymentException("카카오페이 결제준비 실패: " + e.getResponseBodyAsString(), e);
		}
		return response;
	}

	/** 결제승인 */
	public KakaopayApproveResponse approve(KakaopayApproveRequest request) {
		KakaopayApproveResponse response;
		try {
			response = restClient.post()
					.uri(props.baseUrl() + APPROVE_PATH)
					.header("Authorization", "SECRET_KEY " + props.secretKey())
					.contentType(MediaType.APPLICATION_JSON)
					.body(request)
					.retrieve()
					.body(KakaopayApproveResponse.class);
		} catch (RestClientResponseException e) {
			throw new PaymentException("카카오페이 승인 실패: " + e.getResponseBodyAsString(), e);
		}
		return response;
	}
}
