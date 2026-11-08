package com.example.demo.menu.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class MenuController {
		
	    @GetMapping("/")
	    public String index() {
	        return "index"; 
	    }
	    
	    @GetMapping("/menu/list")
	    public String menuList() {
	        return "/menu/list"; 
	    }
	    
	    @GetMapping("/menu/detail")
	    public String menuDetail() {
	        return "/menu/detail"; 
	    }
	    
	    @GetMapping("/menu/test")
	    public String menuTest() {
	        return "/menu/test"; 
	    }
}
