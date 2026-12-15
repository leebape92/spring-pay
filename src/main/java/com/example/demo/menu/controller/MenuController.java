package com.example.demo.menu.controller;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.demo.card.code.CardCompany;
import com.example.demo.common.PaymentException;
import com.example.demo.menu.domain.Menu;
import com.example.demo.menu.domain.MenuCatalog;

import lombok.RequiredArgsConstructor;

/**
 * 메뉴 화면 (INTERNAL 결제 시작점)
 */
@Controller
@RequiredArgsConstructor
public class MenuController {

	private final MenuCatalog menuCatalog;

	@GetMapping("/")
	public String index() {
		String viewName = "index";
		return viewName;
	}

	/** 메뉴 목록 */
	@GetMapping("/menu/list")
	public String menuList(Model model) {
		Map<String, List<Menu>> menusByCategory = menuCatalog.groupByCategory();
		model.addAttribute("menusByCategory", menusByCategory);

		String viewName = "menu/list"; // 앞에 '/' 를 붙이면 jar 실행 시 템플릿을 못 찾을 수 있음
		return viewName;
	}

	/** 주문/결제 화면 */
	@GetMapping("/menu/detail")
	public String menuDetail(@RequestParam("menuId") String menuId, Model model) {
		Menu menu = menuCatalog.findById(menuId);
		if (menu == null) {
			throw new PaymentException("존재하지 않는 메뉴입니다: " + menuId);
		}
		model.addAttribute("menu", menu);
		model.addAttribute("cardCompanies", CardCompany.values());

		String viewName = "menu/detail";
		return viewName;
	}

	/** 예전 테스트 화면 주소 → 메뉴 목록으로 통합 */
	@GetMapping("/menu/test")
	public String menuTest() {
		String redirect = "redirect:/menu/list";
		return redirect;
	}
}
