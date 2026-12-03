package fr.epsi.donjon_marchand.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TestController {

	@GetMapping("/api/test")
	public String test() {
		return "Acces autorise a la route de test";
	}
}
