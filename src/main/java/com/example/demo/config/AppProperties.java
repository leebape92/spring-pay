package com.example.demo.config;

import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * application.yml 의 app.* 설정
 */
@ConfigurationProperties(prefix = "app")
public record AppProperties(String baseUrl, External external) {

	public record External(List<String> allowedExternalUrlPrefixes) {
	}

	/** base-url 기준 절대 URL 생성 (PG 콜백 URL 용) */
	public String url(String path) {
		String base = baseUrl;
		if (base.endsWith("/")) {
			base = base.substring(0, base.length() - 1);
		}
		String fullUrl = base + path;
		return fullUrl;
	}

	/** 외부 채널 externalUrl 허용 여부 */
	public boolean isAllowedExternalUrl(String externalUrl) {
		boolean allowed = false;
		if (externalUrl != null && external != null && external.allowedExternalUrlPrefixes() != null) {
			for (String prefix : external.allowedExternalUrlPrefixes()) {
				if (externalUrl.startsWith(prefix)) {
					allowed = true;
					break;
				}
			}
		}
		return allowed;
	}
}
