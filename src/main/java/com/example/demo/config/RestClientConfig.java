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

@Configuration
public class RestClientConfig {

	// RestClient 인터페이스를 이용하면 Java 또는 Apache HttpClient를 사용하지 않고 연결 가능하다
	// 어떻게? -> JDK 내장 HttpURLConnection클래스의 SimpleClientHttpRequestFactory 사용
//	RestClient restClient = RestClient.create();
//	
//	String result = restClient.get()
//	        .uri("https://api.example.com/data")
//	        .retrieve()
//	        .body(String.class);
	
	// 근데 우리는 커넥션 풀, 타임아웃 설정을 해야하기 때문에 
	// Java 또는 Apache HttpClient를 사용해야함
	
	
//    @Bean
//    public RestClient jdkRestClient() {
//        // 1. JDK 내장 HttpClient 설정
//        java.net.http.HttpClient httpClient = java.net.http.HttpClient.newBuilder()
//                .connectTimeout(Duration.ofSeconds(3))
//                .version(java.net.http.HttpClient.Version.HTTP_2) // HTTP/2 기본 지원
//                .build();
//
//        // 2. RequestFactory 생성 및 타임아웃 지정
//        JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(httpClient);
//        factory.setReadTimeout(Duration.ofSeconds(5));
//
//        return RestClient.builder()
//                .requestFactory(factory)
//                .build();
//    }
    
    
    // 사용하기위해서는 의존성 추가 필요
    // org.apache.httpcomponents.client5:httpclient5
	@Bean
    public RestClient restClient() {
        // 1. 커넥션 타임아웃 전용 설정
		// ConnectionConfig : 서버와 물리적인 소켓(Socket) 연결을 맺는 단계에서 필요한 네트워크 타임아웃 및 소켓 옵션을 정의하는 객체입니다.
        // 2초 이상 비활성화된 커넥션은 재사용 시점에 서버 연결이 유효한지 검사 (Stale Check)
        ConnectionConfig connectionConfig = ConnectionConfig.custom()
                .setConnectTimeout(Timeout.ofSeconds(3)) // 연결(Connect) 타임아웃
                .setValidateAfterInactivity(Timeout.ofSeconds(2))
                .build();

        // 2. 응답(Response) 타임아웃 전용 설정 
        // RequestConfig : 연결이 완료된 후 HTTP 요청을 주고받는 비즈니스 처리 단계에서의 실행 정책을 정의합니다.
        // setConnectionRequestTimeout 추가이유
        // 동시 요청이 몰려 커넥션 풀(MaxConnTotal=200)이 가득 차면, 뒤이어 들어오는 요청은 기존 커넥션이 반납될 때까지 대기(Wait)하게 됩니다.
        // 대기 시간을 제한하지 않으면 요청 쓰레드가 무한정 대기 상태에 빠질 수 있습니다.
        RequestConfig requestConfig = RequestConfig.custom()
                .setResponseTimeout(Timeout.ofSeconds(5)) // 응답/Read 타임아웃
                .setConnectionRequestTimeout(Timeout.ofSeconds(2)) //커넥션 풀에서 커넥션을 빌려오기까지 기다리는 최대 시간
                .build();

        // 3. HTTP 커넥션 풀(Connection Pool)을 생성하고 관리하는 핵심 엔진입니다.
        // HttpClientConnectionManager : 실제 생성된 커넥션 풀을 가리키는 인터페이스입니다.
        // PoolingHttpClientConnectionManagerBuilder : 빌더 패턴을 통해 커넥션 풀을 안전하고 편리하게 구성하도록 도와줍니다.
        HttpClientConnectionManager connectionManager = PoolingHttpClientConnectionManagerBuilder.create()
                .setMaxConnTotal(200)                  // 애플리케이션 전체에서 동시에 유지할 수 있는 최대 TCP 커넥션 개수를 제한하여 메모리 폭주를 방지합니다.
                .setMaxConnPerRoute(50)                // 특정 IP/도메인(Route) 하나당 몰릴 수 있는 최대 커넥션 개수를 제한합니다. (특정 외부 API 병목이 전체 시스템으로 전이되는 것을 막음)
                .setDefaultConnectionConfig(connectionConfig) // ConnectionConfig 주입!
                .build();
        

        // 4. Apache CloseableHttpClient 생성
        // Apache HttpClient의 최상위 로우레벨(Low-level) HTTP 클라이언트 실행체입니다.
        // HttpClients: 다양한 옵션이 조합된 Apache 클라이언트를 빌드해 주는 팩토리/빌더 클래스입니다.
        // CloseableHttpClient: 실제 HTTP 요청(execute())을 수행하는 객체로, 애플리케이션 종료 시 커넥션과 리소스를 해제(close())할 수 있는 자바 AutoCloseable 구조를 가집니다.
        CloseableHttpClient apacheHttpClient = HttpClients.custom()
                .setConnectionManager(connectionManager)
                .setDefaultRequestConfig(requestConfig)
                .evictIdleConnections(Timeout.ofSeconds(30)) // 상대서버에서 커넥션을 끊었지만 커넥션 풀은 그걸 모르는 경우가 있기 때문에 30초 이상 놀고 있는 커넥션은 풀에서 제거
                .build();
        

        // 5. Spring Boot 3.3 RestClient로 최종 연결
        
        // HttpComponentsClientHttpRequestFactory 스프링과 Apache HTTP를 이어주는 어댑터인데 파라미터값에 아무것도 넣지 않았는데?
        // -> 클래스 내부에 Private HttpClient httpClient; 아파치 HTTP 선언 되어있음
        // 아파치 기본 커넥션 풀 도메인당 커넥션 5개 -> 커넥션 설정 
        // MaxConnPerRoute = 5
        // MaxConnTotal = 25
        
        // HttpComponentsClientHttpRequestFactory : Apache의 CloseableHttpClient 엔진을 스프링 프레임워크가 이해할 수 있는 규격(ClientHttpRequestFactory)으로 변환해 주는 어댑터(Adapter)입니다.
        // 이 어댑터 클래스가 중간에서 스프링의 HTTP 요청 명령을 받아서, 내부적으로 연결된 4번 Apache CloseableHttpClient에게 전달하고 응답을 다시 스프링 규격으로 바꿔주는 다리 역할을 합니다.
        HttpComponentsClientHttpRequestFactory factory = 
                new HttpComponentsClientHttpRequestFactory(apacheHttpClient);
        
        
        // [수정 포인트]
        // BufferingClientHttpRequestFactory로 factory를 감싸줍니다.
        // 이렇게 하면 인터셉터에서 response.getBody()를 읽어도 스트림이 소모되지 않고 메모리에 캐싱되어
        // 이후 본 로직에서도 응답 바디를 정상적으로 읽을 수 있습니다.
        ClientHttpRequestFactory bufferingFactory = new BufferingClientHttpRequestFactory(factory);
        
        
        return RestClient.builder()
                .requestFactory(bufferingFactory)
                // [중요 2] 만든 인터셉터를 등록해야 실제 통신 시 거쳐갑니다!
                .requestInterceptor(new ClientHttpRequestInterceptorCustom())
                .build();
        
        // ===================================================================================
        // RestClient 설정 끝
        // ===================================================================================
        
        
        
        
        
        
        
        
        
        // 설정없이 호출되는 이유  RestClient restClient = new RestClient(); 버전도 예제 필요
//        HttpComponentsClientHttpRequestFactory restTemplateRequestFactory = new HttpComponentsClientHttpRequestFactory();
//        RestTemplate restTemplate = new RestTemplate(restTemplateRequestFactory);
//        restTemplate.postForEntity(null, restTemplateRequestFactory, null);
//        
//        // 1. RequestFactory 생성 (기존과 동일)
//        HttpComponentsClientHttpRequestFactory restClientRequestFactory = new HttpComponentsClientHttpRequestFactory();
//        
//        // 2. RestClient 빌더를 통해 requestFactory 등록
//        RestClient restClient = RestClient.builder()
//                .requestFactory(restClientRequestFactory)
//                .build();
//
//        // 3. POST 요청 보내기 (기존 postForEntity 대응)
//        ResponseEntity<Void> response = restClient.post()
//                .uri("https://api.example.com/endpoint") // 요청 URL 지정
//                .body(null)                   // 전송할 객체 (기존 코드의 request body)
//                .retrieve()
//                .toEntity(Void.class);
//        
//        
//        return RestClient.builder()
//                .requestFactory(factory)
//                .build();
    }
}
