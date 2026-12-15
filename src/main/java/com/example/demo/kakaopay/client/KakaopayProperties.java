package com.example.demo.kakaopay.client;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * application.yml 의 kakaopay.*
 *
 * @param cid 가맹점 코드 (테스트: TC0ONETIME)
 */
@ConfigurationProperties(prefix = "kakaopay")
public record KakaopayProperties(String baseUrl, String cid, String secretKey) {
}
