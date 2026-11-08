package com.example.demo.tosspay.controller;


import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.tosspay.dto.TosspayCreateRequestDto;
import com.example.demo.tosspay.dto.TosspayCreateResponseDto;
import com.example.demo.tosspay.service.TosspayInternalService;

import lombok.RequiredArgsConstructor;


@RestController
@RequestMapping("/tosspay/internal")
@RequiredArgsConstructor
public class TosspayInternalController {

    private final TosspayInternalService tosspayInternalService;
    
    
    @PostMapping("/payments/create")
    public ResponseEntity<TosspayCreateResponseDto> tosspayCreatePayments(@RequestBody TosspayCreateRequestDto tosspayCreateRequest) {
    	TosspayCreateResponseDto tosspayCreateResponse = tosspayInternalService.tosspayCreatePayments(tosspayCreateRequest);
	  	System.out.println("tosspayCreateResponse:::" + tosspayCreateResponse);
	  	return ResponseEntity.ok(tosspayCreateResponse);
    }
    
//    @PostMapping("/payment/approve")
//    public ResponseEntity<TosspayApproveResponse> tosspayApproveRequest(@RequestBody TosspayApproveRequest tosspayApproveRequest) {
//        
//    	TosspayApproveResponse tosspayApproveResponse = tosspayInternalService.tosspayApproveRequest(tosspayApproveRequest);
//    	System.out.println("tosspayApproveResponse:::" + tosspayApproveResponse);
//    	return ResponseEntity.ok(tosspayApproveResponse);
//    }
    
    
}
