package com.example.demo.config;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import org.springframework.http.HttpRequest;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.util.StreamUtils;


// 흐름 순서
// RestClient 가 factory.createRequest(uri, httpMethod) 호출
// Factory가 Apache HttpClient를 사용해 HttpComponentsClientHttpRequest (실제 요청 객체)를 생성
// 요청 데이터를 담은 뒤 request.execute() 호출
// Apache HttpClient가 커넥션 풀에서 커넥션을 하나 꺼내 서버로 패킷 전송
// 서버가 응답하면 ClientHttpResponse 객체(상태코드, 헤더, Body Stream)를 반환

public class ClientHttpRequestInterceptorCustom implements ClientHttpRequestInterceptor {

	@Override
    public ClientHttpResponse intercept(HttpRequest request, byte[] body, ClientHttpRequestExecution execution) throws IOException {
        
        // ==========================================
        // 1. [요청 전] 실제로 나가는 패킷 데이터 확인
        // ==========================================
        System.out.println("========== [HTTP REQUEST OUT] ==========");
        System.out.println("URL: " + request.getURI());
        System.out.println("Method: " + request.getMethod());
        System.out.println("Headers: " + request.getHeaders());
//        Content-Length:""
//        HTTP 프로토콜 스펙상 POST나 PUT처럼 요청 본문(Body)이 있는 HTTP 패킷을 보낼 때는, 받는 서버(카카오페이)가 데이터를 어디까지 읽어야 하는지 알 수 있도록 바디 데이터의 크기(Byte 단위)를 알려주는 Content-Length 헤더가 필수로 들어가야 합니다.
//        스프링 내부에서는 아래와 같은 순서로 이 작업이 자동으로 처리됩니다.
//        .body(requestDto)에 넣은 Java 객체를 Jackson 라이브러리가 JSON 문자열로 변환(직렬화)합니다.
//        직렬화된 JSON 문자열의 바이트(Byte) 길이를 계산합니다. (위 테스트 데이터의 경우 정확히 340 바이트가 나온 것입니다)
//        스프링의 HttpComponentsClientHttpRequestFactory가 Apache HttpClient 요청 패킷을 조립하면서 Content-Length: 340 헤더를 자동으로 추가한 뒤 서버로 전송합니다.
        System.out.println("Request Body: " + new String(body, StandardCharsets.UTF_8));

        // ==========================================
        // 2. [실제 통신 실행] 서버로 요청 전송 및 응답 수신
        //    (Apache HttpClient의 execute가 이 안에서 일어남)
        // ==========================================
        ClientHttpResponse response = execution.execute(request, body);
        
        // ==========================================
        // 3. [응답 후] 실제로 들어온 패킷 데이터 확인
        // ==========================================
        String responseBody = StreamUtils.copyToString(response.getBody(), StandardCharsets.UTF_8);
        
        System.out.println("========== [HTTP RESPONSE IN] ==========");
        System.out.println("Status Code: " + response.getStatusCode());
        System.out.println("Response Headers: " + response.getHeaders());
        System.out.println("Response Body: " + responseBody);
        
        
     // [수정 포인트] InputStream 데이터를 byte[]로 전환 후 UTF-8 문자열로 출력
//        byte[] responseBodyBytes = StreamUtils.copyToByteArray(response.getBody());
//        String responseBodyStr = new String(responseBodyBytes, StandardCharsets.UTF_8);
//        System.out.println("Response Body (Raw JSON): " + responseBodyStr);
        
        // 필요하다면 여기서 response를 감싸서(Wrapper) 응답 헤더를 추가하거나 
        // 응답 상태 코드를 변경하는 등의 '응답값 커스텀'이 가능합니다.
        
        return response;
    }

}
