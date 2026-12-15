package com.example.demo.payment.code.converter;

import com.example.demo.payment.code.PayMethod;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/**
 * PayMethod ↔ DB 코드값 변환
 * enum 이름(예: APPROVED)이 아니라 code(예: 20)로 저장합니다.
 */
@Converter
public class PayMethodConverter implements AttributeConverter<PayMethod, String> {

	@Override
	public String convertToDatabaseColumn(PayMethod attribute) {
		String code = null;
		if (attribute != null) {
			code = attribute.getCode();
		}
		return code;
	}

	@Override
	public PayMethod convertToEntityAttribute(String dbData) {
		PayMethod value = PayMethod.fromCode(dbData);
		return value;
	}
}
