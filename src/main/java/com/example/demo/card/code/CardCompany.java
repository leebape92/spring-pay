package com.example.demo.card.code;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum CardCompany {

	SHINHAN("01", "신한카드"),
	KB("02", "국민카드"),
	HYUNDAI("03", "현대카드"),
	SAMSUNG("04", "삼성카드"),
	LOTTE("05", "롯데카드");

	private final String code;
	private final String label;

	/** 없으면 null */
	public static CardCompany fromCode(String code) {
		CardCompany found = null;
		for (CardCompany company : values()) {
			if (company.code.equals(code)) {
				found = company;
				break;
			}
		}
		return found;
	}
}
