package com.example.demo.tosspay.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import com.example.demo.tosspay.dto.TosspayCreateRequestDto;
import com.example.demo.tosspay.dto.TosspayCreateResponseDto;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TosspayInternalService {
	
	private final RestClient restClient;
	
	@Value("${tosspay.api-key}")
    private String apiKey;
	
	// 테스트용 API Key (실 운영 시 yml/properties 파일로 분리 권장)
    private static final String TOSS_PAYMENT_URL = "https://pay.toss.im/api/v2/payments";
    
    
	public TosspayCreateResponseDto tosspayCreatePayments(TosspayCreateRequestDto tosspayCreateRequestDto) {
		// 1. 테스트 요청 DTO 변수 생성 및 데이터 할당
		TosspayCreateRequestDto tosspayTestCreateRequestDto = new TosspayCreateRequestDto(
                apiKey,                                               // apiKey (테스트용 가맹점 API KEY)
                "order_20260727_0001111",                                // orderNo (주문번호)
                4500,                                                 // amount (결제 금액)
                0,                                                    // amountTaxFree (비과세 금액)
                "아이스 아메리카노",                                   // productDesc (상품명)
                "http://localhost:8080/tosspay/createSuccess.html",                // retUrl (성공시 리다이렉트 URL)
                "http://localhost:8080/tosspay/page/internal/cancel", // retCancelUrl (취소시 리다이렉트 URL)
                null,// resultCallback (결제 결과 콜백 URL) -> resultCallBack URL은 해당 가맹점의 URL 혹은 외부 아이피로 지정해 주어야 합니다.
                false,                                                 // autoExecute (자동 승인 여부)
                "V2"                                                  // callbackVersion
        );
		
		// 2. RestClient를 사용한 토스페이 API 호출
		TosspayCreateResponseDto tosspayTestCreateResponseDto = restClient.post()
                .uri("https://pay.toss.im/api/v2/payments")
                .contentType(MediaType.APPLICATION_JSON)
                .body(tosspayTestCreateRequestDto)
                .retrieve()
                .body(TosspayCreateResponseDto.class);
		
		return tosspayTestCreateResponseDto;
	}
	

//	public TosspayApproveResponse tosspayApproveRequest(TosspayApproveRequest tosspayApproveRequest) {
//		// 1. Authorization 헤더 생성 (SecretKey + ":" 을 Base64 인코딩)
//        String valueToEncode = secretKey + ":";
//        String encodedAuth = Base64.getEncoder().encodeToString(valueToEncode.getBytes(StandardCharsets.UTF_8));
//
//        // 2. TossPayments 승인 API 호출 (RestClient 사용)
//        TosspayApproveResponse approveResponse = restClient.post()
//                .uri("https://api.tosspayments.com/v1/payments/confirm")
//                .header("Authorization", "Basic " + encodedAuth)
//                .contentType(MediaType.APPLICATION_JSON)
//                .body(tosspayApproveRequest)
//                .retrieve()
//                .body(TosspayApproveResponse.class);
//
//        // 3. 로그 출력
//        System.out.println("tosspayApproveRequest ::: " + approveResponse);
//
//        return approveResponse;
//	}




}
