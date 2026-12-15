package com.example.demo.config;

import org.apache.hc.client5.http.config.ConnectionConfig;
import org.apache.hc.client5.http.config.RequestConfig;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManagerBuilder;
import org.apache.hc.client5.http.io.HttpClientConnectionManager;
import org.apache.hc.core5.util.Timeout;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.BufferingClientHttpRequestFactory;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

/**
 * 외부 API(카카오페이, 토스페이 등) 호출용 RestClient 설정
 *
 * [요청 흐름] (실행 순서: 바깥 → 안쪽)
 * RestClient → 인터셉터(패킷 로그) → BufferingClientHttpRequestFactory → HttpComponentsClientHttpRequestFactory → Apache CloseableHttpClient(커넥션 풀) → 서버
 *
 * [코드 작성 순서] (생성 순서: 안쪽 → 바깥)
 * 각 객체가 앞에서 만든 객체를 감싸는 구조라서, 가장 안쪽(Apache 설정)부터 만들고 마지막에 RestClient 를 만듭니다.
 *
 * 왜 Apache HttpClient 를 직접 설정하나?
 * - RestClient.create() 처럼 설정 없이 써도 동작은 합니다. 스프링이 클래스패스의 HTTP 라이브러리를 찾아 기본값으로 연결합니다.
 *   (이 프로젝트는 httpclient5 의존성이 있어 Apache HttpClient 가 쓰이고, 없으면 JDK 내장 HttpClient 계열이 쓰입니다.)
 * - 하지만 기본값은 커넥션 풀이 작고(전체 25개, 도메인당 5개) 타임아웃이 우리 서비스에 맞춰져 있지 않습니다.
 * - 결제 API 는 "응답이 안 와서 스레드가 무한정 묶이는 상황"을 반드시 막아야 하므로 타임아웃과 풀을 직접 정합니다.
 *
 * 의존성: implementation 'org.apache.httpcomponents.client5:httpclient5'
 */
@Configuration
public class RestClientConfig {

	@Bean
	public RestClient restClient() {

		// =============================================================================
		// 1. ConnectionConfig : TCP 연결(소켓) 단계 설정
		// =============================================================================
		// - connectTimeout        : 상대 서버와 TCP 연결을 맺기까지 기다리는 최대 시간 (3초)
		// - validateAfterInactivity: 2초 이상 쉬었던 커넥션을 다시 꺼낼 때 아직 살아있는지 검사 (Stale Check)
		//                           → 상대 서버가 이미 끊은 커넥션으로 요청을 보내 실패하는 것을 줄임
		ConnectionConfig connectionConfig = ConnectionConfig.custom()
				.setConnectTimeout(Timeout.ofSeconds(3))
				.setValidateAfterInactivity(Timeout.ofSeconds(2))
				.build();

		// =============================================================================
		// 2. RequestConfig : 연결 이후 HTTP 요청/응답 단계 설정
		// =============================================================================
		// - responseTimeout          : 요청을 보낸 뒤 응답 데이터가 오기까지 기다리는 최대 시간 (5초, 흔히 말하는 Read Timeout)
		// - connectionRequestTimeout : 커넥션 풀에서 커넥션을 빌려오기까지 기다리는 최대 시간 (2초)
		//                              → 동시 요청이 몰려 풀이 가득 차면 뒤 요청은 반납을 기다리는데,
		//                                이 값이 없으면 요청 스레드가 무한정 대기할 수 있음
		RequestConfig requestConfig = RequestConfig.custom()
				.setResponseTimeout(Timeout.ofSeconds(5))
				.setConnectionRequestTimeout(Timeout.ofSeconds(2))
				.build();

		// =============================================================================
		// 3. 커넥션 풀 (PoolingHttpClientConnectionManager)
		// =============================================================================
		// TCP 연결을 매번 새로 맺지 않고 재사용해서 연결 비용(3-way handshake, TLS handshake)을 줄입니다.
		// - maxConnTotal   : 애플리케이션 전체에서 동시에 유지할 최대 커넥션 수 (200)
		// - maxConnPerRoute: 도메인(Route) 하나당 최대 커넥션 수 (50)
		//                    → 카카오가 느려져도 카카오용 커넥션은 50개까지만 묶여서, 토스 등 다른 API 호출에는 영향이 덜 감
		// (Apache 기본값: 전체 25, 도메인당 5)
		HttpClientConnectionManager connectionManager = PoolingHttpClientConnectionManagerBuilder.create()
				.setMaxConnTotal(200)
				.setMaxConnPerRoute(50)
				.setDefaultConnectionConfig(connectionConfig) // 1번 설정 적용
				.build();

		// =============================================================================
		// 4. Apache CloseableHttpClient : 실제 HTTP 통신을 수행하는 엔진
		// =============================================================================
		// - evictIdleConnections: 30초 이상 사용되지 않은 커넥션은 백그라운드에서 풀에서 제거
		//   → 상대 서버(또는 중간 방화벽/LB)가 몰래 끊은 커넥션이 풀에 계속 남아있는 것을 방지
		CloseableHttpClient apacheHttpClient = HttpClients.custom()
				.setConnectionManager(connectionManager)   // 3번 풀 적용
				.setDefaultRequestConfig(requestConfig)    // 2번 설정 적용
				.evictIdleConnections(Timeout.ofSeconds(30))
				.build();

		// =============================================================================
		// 5. HttpComponentsClientHttpRequestFactory : 스프링 ↔ Apache 어댑터
		// =============================================================================
		// 스프링의 요청 규격(ClientHttpRequestFactory)을 Apache HttpClient 호출로 바꿔주는 다리 역할입니다.
		// 참고: new HttpComponentsClientHttpRequestFactory() 처럼 인자 없이 만들면
		//       내부에서 Apache 기본 HttpClient(기본 풀 25/5, 우리 타임아웃 미적용)를 만들어 씁니다.
		//       그래서 위에서 만든 apacheHttpClient 를 직접 넘겨줍니다.
		HttpComponentsClientHttpRequestFactory factory =
				new HttpComponentsClientHttpRequestFactory(apacheHttpClient);

		// =============================================================================
		// 6. BufferingClientHttpRequestFactory : 응답 바디 재사용
		// =============================================================================
		// 응답 바디(InputStream)는 원래 한 번 읽으면 끝입니다.
		// 인터셉터에서 로그용으로 먼저 읽으면 이후 .body(Xxx.class) 변환 때 빈 값이 됩니다.
		// 이 래퍼로 감싸면 바디를 메모리에 담아두므로 인터셉터와 본 로직 모두 읽을 수 있습니다.
		// 주의: 바디 전체를 메모리에 올리므로 대용량 파일 다운로드 같은 API 에는 쓰지 않습니다.
		ClientHttpRequestFactory bufferingFactory = new BufferingClientHttpRequestFactory(factory);

		// =============================================================================
		// 7. RestClient 생성 (Spring Framework 6.1 / Spring Boot 3.2 부터 제공)
		// =============================================================================
		RestClient restClient = RestClient.builder()
				.requestFactory(bufferingFactory)
				.requestInterceptor(new ClientHttpRequestInterceptorCustom()) // 등록해야 요청마다 거쳐감
				.build();
		return restClient;
	}

	// =================================================================================
	// [참고] 다른 방식들 (학습용, 사용하지 않음)
	// =================================================================================
	//
	// (A) 설정 없이 바로 사용
	//     RestClient 는 인터페이스라 new 로 만들 수 없고, create() 나 builder() 로 만듭니다.
	//
	//     RestClient restClient = RestClient.create();
	//     String result = restClient.get()
	//             .uri("https://api.example.com/data")
	//             .retrieve()
	//             .body(String.class);
	//
	// (B) JDK 내장 HttpClient 사용 (추가 의존성 없음, HTTP/2 지원)
	//     풀 세부 설정은 Apache 보다 제한적이라, 이 프로젝트는 Apache 를 사용합니다.
	//
	//     java.net.http.HttpClient httpClient = java.net.http.HttpClient.newBuilder()
	//             .connectTimeout(Duration.ofSeconds(3))
	//             .version(java.net.http.HttpClient.Version.HTTP_2)
	//             .build();
	//     JdkClientHttpRequestFactory jdkFactory = new JdkClientHttpRequestFactory(httpClient);
	//     jdkFactory.setReadTimeout(Duration.ofSeconds(5));
	//     RestClient jdkRestClient = RestClient.builder()
	//             .requestFactory(jdkFactory)
	//             .build();
	//
	// (C) RestTemplate(구 방식) vs RestClient(신 방식) 같은 POST 요청 비교
	//
	//     // RestTemplate
	//     RestTemplate restTemplate = new RestTemplate(factory);
	//     ResponseEntity<Void> r1 = restTemplate.postForEntity("https://api.example.com/endpoint", requestBody, Void.class);
	//
	//     // RestClient
	//     ResponseEntity<Void> r2 = restClient.post()
	//             .uri("https://api.example.com/endpoint")
	//             .body(requestBody)
	//             .retrieve()
	//             .toEntity(Void.class);
}