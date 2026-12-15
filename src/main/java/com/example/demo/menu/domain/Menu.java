package com.example.demo.menu.domain;

/**
 * 카페 메뉴
 *
 * @param id          메뉴 ID (결제 요청 시 이 값만 넘기고, 가격은 서버가 결정)
 * @param category    분류 (커피/논커피/디저트)
 * @param name        메뉴명
 * @param price       단가(원)
 * @param emoji       화면 표시용 아이콘
 * @param description 한 줄 설명
 */
public record Menu(String id, String category, String name, int price, String emoji, String description) {
}
