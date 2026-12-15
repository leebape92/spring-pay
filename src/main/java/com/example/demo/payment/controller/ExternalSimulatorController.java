package com.example.demo.payment.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.example.demo.config.AppProperties;
import com.example.demo.menu.domain.Menu;
import com.example.demo.menu.domain.MenuCatalog;

import lombok.RequiredArgsConstructor;

/**
 * [책임] 외부 제휴사 역할을 대신하는 테스트 화면
 * 실제로는 제휴사 서버가 /api/external/{card|kakaopay|tosspay}/... 를 호출하고,
 * 결제창이 끝나면 externalUrl 아래 제휴사 페이지(/approve|cancel|fail/test.html)로 돌아갑니다.
 * 테스트용 제휴사 페이지는 static/external/ 에 있습니다.
 */
@Controller
@RequiredArgsConstructor
public class ExternalSimulatorController {

	private final MenuCatalog menuCatalog;
	private final AppProperties appProperties;

	@GetMapping("/external/simulator")
	public String simulator(Model model) {
		List<Menu> menus = menuCatalog.findAll();
		String externalUrl = appProperties.url("/external"); // 제휴사 주소 (static/external/)
		model.addAttribute("menus", menus);
		model.addAttribute("externalUrl", externalUrl);

		String viewName = "external/simulator";
		return viewName;
	}
}
