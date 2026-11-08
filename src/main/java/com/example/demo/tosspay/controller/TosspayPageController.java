package com.example.demo.tosspay.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/tosspay/page") // URL 클래스 매핑은 여기에 지정해야 합니다!
public class TosspayPageController {

    @GetMapping("internal/tosspayIndex")
    public String tosspayIndex() {
        return "tosspay/internal/tossIndex"; //
    }
	
    @GetMapping("internal/tosspayReady")
    public String tosspayReady() {
        return "tosspay/internal/tossReady"; //
    }
    
    @GetMapping("internal/callback")
    public String tossCallback() {
        return "tosspay/internal/tossApprove"; //
    }
    
    @GetMapping("internal/tossApprove")
    public String tossSuccess() {
        return "tosspay/internal/tossApprove"; //
    }
   

}