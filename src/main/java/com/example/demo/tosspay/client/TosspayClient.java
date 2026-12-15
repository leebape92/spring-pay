package com.example.demo.tosspay.client;

import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import com.example.demo.common.PaymentException;
import com.example.demo.tosspay.client.dto.TosspayCreateRequest;
import com.example.demo.tosspay.client.dto.TosspayCreateResponse;
import com.example.demo.tosspay.client.dto.TosspayExecuteRequest;
import com.example.demo.tosspay.client.dto.TosspayExecuteResponse;

import lombok.RequiredArgsConstructor;

/**
 * [책임] 토스페이 서버와의 HTTP 통신만 담당
 * (code 확인, 금액 검증 등 응답 해석은 TosspayService 가 결정)
 */
@Component
@RequiredArgsConstructor
public class TosspayClient {

	private static final String CREATE_PATH = "/api/v2/payments";
	private static final String EXECUTE_PATH = "/api/v2/execute";

	private final RestClient restClient;
	private final TosspayProperties props;

	/** 결제생성 */
	public TosspayCreateResponse create(TosspayCreateRequest request) {
		TosspayCreateResponse response;
		try {
			response = restClient.post()
					//.uri(props.baseUrl() + CREATE_PATH)
					.uri("https://pay.toss.im/payfront/demo/payments")
					.contentType(MediaType.APPLICATION_JSON)
					.body(request)
					.retrieve()
					.body(TosspayCreateResponse.class);
		} catch (RestClientResponseException e) {
			throw new PaymentException("토스페이 결제생성 실패: " + e.getResponseBodyAsString(), e);
		}
		return response;
	}

	/** 가맹점 결제승인 */
	public TosspayExecuteResponse execute(TosspayExecuteRequest request) {
		TosspayExecuteResponse response;
		try {
			response = restClient.post()
					.uri(props.baseUrl() + EXECUTE_PATH)
					.contentType(MediaType.APPLICATION_JSON)
					.body(request)
					.retrieve()
					.body(TosspayExecuteResponse.class);
		} catch (RestClientResponseException e) {
			throw new PaymentException("토스페이 승인 실패: " + e.getResponseBodyAsString(), e);
		}
		return response;
	}
}
