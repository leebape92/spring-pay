package com.example.demo.tosspay.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TosspayCreateResponseDto {
	private Integer code;         // 0: 성공, 이외: 에러 코드
    private String checkoutPage;  // 사용자를 리다이렉트시킬 결제 페이지 URL (카카오페이의 next_redirect_pc_url 역할)
    private String payToken;      // 토스 결제 고유 토큰 (카카오페이의 tid 역할)
    private String msg;           // 실패 원인 메시지 (에러 발생 시)
}
