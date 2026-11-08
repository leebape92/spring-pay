package com.example.demo.tosspay.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TosspayCreateRequestDto {
	private String apiKey;          // 토스에서 발급받은 가맹점 API KEY
    private String orderNo;         // 가맹점 주문번호
    private Integer amount;         // 결제 금액
    private Integer amountTaxFree;  // 비과세 금액
    private String productDesc;     // 상품 설명(상품명)
    private String retUrl;          // 결제 성공 후 이동할 URL
    private String retCancelUrl;    // 결제 취소 시 이동할 URL
    private String resultCallback;  // 결제 결과를 전달받을 웹훅 URL (선택)
    private Boolean autoExecute;    // 자동 승인 여부 (true 권장)
    private String callbackVersion; // 콜백 버전 (V2 고정)
}
