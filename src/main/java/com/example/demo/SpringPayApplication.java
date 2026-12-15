package com.example.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan // app.*, kakaopay.*, tosspay.* 설정 바인딩
public class SpringPayApplication {

	public static void main(String[] args) {
		SpringApplication.run(SpringPayApplication.class, args);
	}

}
