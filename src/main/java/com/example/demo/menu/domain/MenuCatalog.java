package com.example.demo.menu.domain;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

/**
 * 테스트용 카페 메뉴판 (추후 DB 상품 테이블로 교체)
 *
 * 결제 금액은 반드시 이 메뉴판(서버) 기준으로 계산합니다.
 * 화면에서 넘어온 가격을 그대로 PG에 보내면 개발자도구로 금액을 바꿔 결제할 수 있기 때문입니다.
 */
@Component
public class MenuCatalog {

	private final List<Menu> menus = List.of(
			new Menu("AMERICANO",    "커피",   "아메리카노",      4000, "☕", "고소한 원두의 기본 블랙커피"),
			new Menu("CAFE_LATTE",   "커피",   "카페라떼",        4500, "🥛", "에스프레소에 부드러운 우유"),
			new Menu("VANILLA_LATTE","커피",   "바닐라 라떼",     5000, "🍦", "달콤한 바닐라 시럽 라떼"),
			new Menu("CARAMEL_MAC",  "커피",   "카라멜 마키아토", 5500, "🍮", "카라멜 드리즐을 올린 라떼"),
			new Menu("COLD_BREW",    "커피",   "콜드브루",        4800, "🧊", "12시간 저온 추출"),
			new Menu("GREEN_TEA",    "논커피", "녹차 라떼",       5000, "🍵", "제주 말차와 우유"),
			new Menu("CHOCO_LATTE",  "논커피", "초코 라떼",       5000, "🍫", "진한 초콜릿 음료"),
			new Menu("LEMONADE",     "논커피", "레몬에이드",      5500, "🍋", "상큼한 수제 레몬청 에이드"),
			new Menu("CHEESECAKE",   "디저트", "뉴욕 치즈케이크", 6500, "🍰", "꾸덕한 크림치즈 케이크"),
			new Menu("CROISSANT",    "디저트", "버터 크루아상",   3800, "🥐", "겹겹이 바삭한 크루아상"),
			new Menu("TIRAMISU",     "디저트", "티라미수",        6800, "🍨", "마스카포네 크림과 에스프레소")
	);

	public List<Menu> findAll() {
		List<Menu> allMenus = menus;
		return allMenus;
	}

	/** 없으면 null */
	public Menu findById(String id) {
		Menu found = null;
		for (Menu menu : menus) {
			if (menu.id().equals(id)) {
				found = menu;
				break;
			}
		}
		return found;
	}

	/** 카테고리 순서를 유지한 그룹핑 (화면 표시용) */
	public Map<String, List<Menu>> groupByCategory() {
		Map<String, List<Menu>> grouped = new LinkedHashMap<>();
		for (Menu menu : menus) {
			grouped.computeIfAbsent(menu.category(), key -> new ArrayList<>()).add(menu);
		}
		return grouped;
	}
}
