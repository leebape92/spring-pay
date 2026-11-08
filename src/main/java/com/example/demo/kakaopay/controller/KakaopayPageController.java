package com.example.demo.kakaopay.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/kakaopay/page") // URL 클래스 매핑은 여기에 지정해야 합니다!
public class KakaopayPageController {
    /**
     * 1. 결제 주문 화면 보여주기 (GET)
     * 주소: http://localhost:8080/payment
     */
    @GetMapping("/internal/ready")
    public String kakaoPayReadyPage() {
    	// http://localhost:8080/kakaopay/page/internal/ready
    	System.out.println("11111111111");
        return "kakaopay/internal/ready"; //
    }
   
   @GetMapping("/internal/success")
   public String kakaopayInternalSuccessPage(@RequestParam("pg_token") String pgToken, Model model) {
	   System.out.println("kakaopayInternalSuccessPage pgToken:::" + pgToken);
       // 화면으로 pg_token을 넘겨주어 HTML이 로드될 때 승인 API를 호출하도록 함
       model.addAttribute("pgToken", pgToken);
       return "kakaopay/internal/success"; // templates/channel/success.html
   }
   
   @GetMapping("/external/ready")
   public String kakaoPayExternalReadyPage() {
   	System.out.println("11111111111");
       return "kakaopay/external/ready";
   }
}
