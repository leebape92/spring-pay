package com.example.demo.config;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpRequest;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.util.StreamUtils;

import lombok.extern.log4j.Log4j2;

/**
 * 외부 API 요청/응답 패킷 로그 인터셉터
 *
 * <pre>
 * [호출 흐름]
 * 1. RestClient 가 factory.createRequest(uri, httpMethod) 호출
 * 2. Factory 가 Apache HttpClient 를 사용해 HttpComponentsClientHttpRequest(실제 요청 객체) 생성
 * 3. 요청 데이터를 담은 뒤 request.execute() 호출 → 이 인터셉터의 intercept() 실행
 * 4. Apache HttpClient 가 커넥션 풀에서 커넥션을 하나 꺼내 서버로 패킷 전송
 * 5. 서버가 응답하면 ClientHttpResponse 객체(상태코드, 헤더, Body Stream) 반환
 * </pre>
 */
@Log4j2
public class ClientHttpRequestInterceptorCustom implements ClientHttpRequestInterceptor {

	@Override
	public ClientHttpResponse intercept(HttpRequest request, byte[] body, ClientHttpRequestExecution execution) throws IOException {

		// ==========================================
		// 1. [요청 전] 실제로 나가는 패킷 데이터 확인
		// ==========================================
		log.debug("========== [HTTP REQUEST OUT] ==========");
		log.debug("URL: {}" + request.getURI());
		log.debug("Method {}:" + request.getMethod());
		log.info("Method {}:" + request.getMethod());

		// Authorization(카카오 SECRET_KEY)은 로그에 그대로 남지 않도록 마스킹
		// (원본 헤더는 건드리지 않고 복사본을 만들어서 마스킹)
		HttpHeaders loggedHeaders = new HttpHeaders();
		loggedHeaders.putAll(request.getHeaders());
		if (loggedHeaders.containsKey(HttpHeaders.AUTHORIZATION)) {
			loggedHeaders.set(HttpHeaders.AUTHORIZATION, "****");
		}
		log.info("Headers: {}", loggedHeaders);

		// [Content-Length 헤더]
		// POST/PUT 처럼 요청 본문(Body)이 있는 패킷은, 받는 서버(카카오페이)가 데이터를 어디까지 읽을지 알 수 있도록
		// 바디 크기(Byte)를 알려주는 Content-Length 헤더가 필수입니다. 스프링 내부에서 아래 순서로 자동 처리됩니다.
		// 1) .body(requestDto) 에 넣은 Java 객체를 Jackson 이 JSON 문자열로 변환(직렬화)
		// 2) 직렬화된 JSON 의 바이트(Byte) 길이 계산 (예: 테스트 데이터는 340 바이트)
		// 3) HttpComponentsClientHttpRequestFactory 가 Apache HttpClient 패킷을 조립하면서 Content-Length: 340 헤더를 추가해 전송
		log.info("Request Body: {}", new String(body, StandardCharsets.UTF_8));

		// ==========================================
		// 2. [실제 통신 실행] 서버로 요청 전송 및 응답 수신
		//    (Apache HttpClient 의 execute 가 이 안에서 일어남)
		// ==========================================
		ClientHttpResponse response = execution.execute(request, body);

		// ==========================================
		// 3. [응답 후] 실제로 들어온 패킷 데이터 확인
		// ==========================================
		// 응답 Body 는 Stream 이라 원래 한 번만 읽을 수 있습니다.
		// RestClientConfig 에서 BufferingClientHttpRequestFactory 로 감쌌기 때문에
		// 여기서 읽어도 이후 본 로직(.body(Xxx.class))에서 다시 읽을 수 있습니다.
		String responseBody = StreamUtils.copyToString(response.getBody(), StandardCharsets.UTF_8);

		log.info("========== [HTTP RESPONSE IN] ==========");
		log.info("Status Code: {}", response.getStatusCode());
		log.info("Response Headers: {}", response.getHeaders());
		log.info("Response Body: {}", responseBody);

		// [참고] InputStream 을 byte[] 로 바꾼 뒤 UTF-8 문자열로 출력하는 방법
//		byte[] responseBodyBytes = StreamUtils.copyToByteArray(response.getBody());
//		String responseBodyStr = new String(responseBodyBytes, StandardCharsets.UTF_8);
//		log.info("Response Body (Raw JSON): {}", responseBodyStr);

		// 필요하다면 여기서 response 를 감싸서(Wrapper) 응답 헤더를 추가하거나
		// 응답 상태 코드를 변경하는 등의 '응답값 커스텀'이 가능합니다.
		return response;
	}

}