package com.example.demo.payment.code.converter;

import com.example.demo.payment.code.PayChannel;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/**
 * PayChannel ↔ DB 코드값 변환
 * enum 이름(예: APPROVED)이 아니라 code(예: 20)로 저장합니다.
 */
@Converter
public class PayChannelConverter implements AttributeConverter<PayChannel, String> {

	@Override
	public String convertToDatabaseColumn(PayChannel attribute) {
		String code = null;
		if (attribute != null) {
			code = attribute.getCode();
		}
		return code;
	}

	@Override
	public PayChannel convertToEntityAttribute(String dbData) {
		PayChannel value = PayChannel.fromCode(dbData);
		return value;
	}
}
