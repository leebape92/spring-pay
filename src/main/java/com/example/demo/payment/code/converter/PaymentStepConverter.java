package com.example.demo.payment.code.converter;

import com.example.demo.payment.code.PaymentStep;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/**
 * PaymentStep ↔ DB 코드값 변환
 * enum 이름(예: APPROVED)이 아니라 code(예: 20)로 저장합니다.
 */
@Converter
public class PaymentStepConverter implements AttributeConverter<PaymentStep, String> {

	@Override
	public String convertToDatabaseColumn(PaymentStep attribute) {
		String code = null;
		if (attribute != null) {
			code = attribute.getCode();
		}
		return code;
	}

	@Override
	public PaymentStep convertToEntityAttribute(String dbData) {
		PaymentStep value = PaymentStep.fromCode(dbData);
		return value;
	}
}
