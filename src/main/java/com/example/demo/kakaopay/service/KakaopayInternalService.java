package com.example.demo.kakaopay.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import com.example.demo.kakaopay.dto.KakaopayApproveRequest;
import com.example.demo.kakaopay.dto.KakaopayApproveResponse;
import com.example.demo.kakaopay.dto.KakaopayReadyRequest;
import com.example.demo.kakaopay.dto.KakaopayReadyResponse;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class KakaopayInternalService {
	
	
	private final RestClient restClient;
	
	@Value("${kakaopay.secret-key}")
    private String secretKey;
	
	// 테스트결제
	// 가맹점 코드:TC0ONETIME
	// 시크릿키 : Secret key(dev)
	
	/**
	 * 카카오페이 결제 준비 요청
	 */
	public KakaopayReadyResponse KakaopayInternalReady(KakaopayReadyRequest requestDto) {
		
		// 1. 테스트 요청 DTO 변수 생성 및 데이터 할당
        KakaopayReadyRequest requestTestDto = new KakaopayReadyRequest(
                "TC0ONETIME",                           // cid (테스트용 가맹점 코드)
                "order_20260727_0001",                  // partner_order_id
                "user_12345",                           // partner_user_id
                "아이스 아메리카노",                      // item_name
                1,                                      // quantity
                4500,                                   // total_amount
                0,                                      // tax_free_amount
                // "http://localhost:8080/kakaopay/page/internal/success", // approval_url
                "http://localhost:8080/succTest.html", // approval_url
                "http://localhost:8080/kakaopay/page/internal/cancel",  // cancel_url
                "http://localhost:8080/kakaopay/page/internal/fail"     // fail_url
        );
	    
	    KakaopayReadyResponse readyResponse = restClient.post()
	            .uri("https://open-api.kakaopay.com/online/v1/payment/ready")
	            .header("Authorization", "SECRET_KEY " + secretKey)
	            .contentType(MediaType.APPLICATION_JSON)
	            .body(requestTestDto)
	            .retrieve()
	            .body(KakaopayReadyResponse.class);
	    
	    System.out.println("KakaopayInternalReady :::" + readyResponse);

	    return readyResponse;
	}
	
	/**
     * 2. 카카오페이 최종 결제 승인 요청 (pg_token + tid)
     */
    public KakaopayApproveResponse kakaopayInternalApprove(String tid, String pgToken) {
        
        // 1. 승인 요청 DTO 변수 생성 및 데이터 할당 (Ready 단계의 cid, partner_order_id, partner_user_id와 일치해야 함)
        KakaopayApproveRequest approveTestRequest = new KakaopayApproveRequest(
                "TC0ONETIME",           // cid (테스트용 가맹점 코드)
                tid,                    // Ready 응답으로 받은 거래 고유 번호 (TID)
                "order_20260727_0001",  // partner_order_id (Ready 요청 시 보낸 값)
                "user_12345",           // partner_user_id (Ready 요청 시 보낸 값)
                pgToken                 // 카카오페이 리다이렉트(success) 시 URL 파라미터로 전달받은 승인 토큰
        );

        // 2. KakaoPay 승인 API 호출 (RestClient)
        KakaopayApproveResponse approveResponse = restClient.post()
                .uri("https://open-api.kakaopay.com/online/v1/payment/approve")
                .header("Authorization", "SECRET_KEY " + secretKey)
                .contentType(MediaType.APPLICATION_JSON)
                .body(approveTestRequest)
                .retrieve()
                .body(KakaopayApproveResponse.class);

        // 3. 로그 출력
        System.out.println("kakaopayInternalApprove ::: " + approveResponse);

        return approveResponse;
    }
}
