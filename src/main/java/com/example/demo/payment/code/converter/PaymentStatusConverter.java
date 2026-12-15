package com.example.demo.payment.code.converter;

import com.example.demo.payment.code.PaymentStatus;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/**
 * PaymentStatus ↔ DB 코드값 변환
 * enum 이름(예: APPROVED)이 아니라 code(예: 20)로 저장합니다.
 */
@Converter
public class PaymentStatusConverter implements AttributeConverter<PaymentStatus, String> {

	@Override
	public String convertToDatabaseColumn(PaymentStatus attribute) {
		String code = null;
		if (attribute != null) {
			code = attribute.getCode();
		}
		return code;
	}

	@Override
	public PaymentStatus convertToEntityAttribute(String dbData) {
		PaymentStatus value = PaymentStatus.fromCode(dbData);
		return value;
	}
}
