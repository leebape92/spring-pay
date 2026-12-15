package com.example.demo.tosspay.client;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * application.yml 의 tosspay.*
 * apiKey 는 브라우저에 절대 노출하지 말 것 (서버 → 토스 요청 body 에만 사용)
 */
@ConfigurationProperties(prefix = "tosspay")
public record TosspayProperties(String baseUrl, String apiKey) {
}
