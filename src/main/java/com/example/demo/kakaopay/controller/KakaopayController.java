package com.example.demo.kakaopay.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.kakaopay.dto.KakaopayApproveResponse;
import com.example.demo.kakaopay.dto.KakaopayReadyRequest;
import com.example.demo.kakaopay.dto.KakaopayReadyResponse;
import com.example.demo.kakaopay.service.KakaopayExternalService;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@RestController
@RequestMapping("/kakaopay")
public class KakaopayController {

    private final KakaopayExternalService kakaopayExternalService;

    @PostMapping("/ready")
    public ResponseEntity<KakaopayReadyResponse> kakaopayExternalReady(@RequestBody KakaopayReadyRequest kakaoPayReadyRequest, HttpSession session) {
        KakaopayReadyResponse response = kakaopayExternalService.kakaopayExternalReadyService(kakaoPayReadyRequest);

        // ★ 중요: 카카오페이가 발행해준 tid를 세션에 저장해둡니다! -> 디비저장 방식으로 변경해야할듯
        // 승인 시 필요한 거래 정보 세션(또는 Redis/DB) 보관
        session.setAttribute("tid", response.getTid());
        session.setAttribute("orderId", kakaoPayReadyRequest.getPartner_order_id());
        session.setAttribute("userId", kakaoPayReadyRequest.getPartner_user_id());
        
        return ResponseEntity.ok(response);
    };
    
    /**
     * 카카오 결제 성공 콜백
     * pg_token을 받아 세션의 tid와 함께 승인(Approve) API 호출
     */
//    @GetMapping("/success")
//    public String success(@RequestParam("pg_token") String pgToken, HttpSession session, Model model) {
//        String tid = (String) session.getAttribute("tid");
//
//        // 💡 핵심: pg_token과 tid로 최종 결제 승인 API 호출
//        KakaoPayApproveResponse approveResponse = kakaoPayService.KakaoPayApprove(tid, pgToken);
//
//        // 사용 완료된 tid 세션에서 제거
//        session.removeAttribute("tid");
//
//        // 화면(HTML)에 최종 결제 정보 전달
//        model.addAttribute("approveInfo", approveResponse);
//
//        return "payment/success";
//    }
    
//    @GetMapping("/success")
//    public String successPage(@RequestParam("pg_token") String pgToken, Model model) {
//        // 화면으로 pg_token을 넘겨주어 HTML이 로드될 때 승인 API를 호출하도록 함
//        model.addAttribute("pgToken", pgToken);
//        return "channel/success"; // templates/channel/success.html
//    }
    
    
    @PostMapping("/approve")
    public ResponseEntity<KakaopayApproveResponse> kakaoPayExternalApproveService(@RequestBody String pgToken, HttpSession session) {
        
        String tid = (String) session.getAttribute("tid");
        String orderId = (String) session.getAttribute("orderId");
        String userId = (String) session.getAttribute("userId");

        // 기간계 승인 DTO 생성
        KakaopayApproveResponse approveResponse = kakaopayExternalService.kakaopayExternalApproveService(tid, pgToken);

        // MCI 통신을 통해 기간계 KakaoPayApprove 호출

        // 세션 비우기
        session.removeAttribute("tid");

        return ResponseEntity.ok(approveResponse);
    }
}
