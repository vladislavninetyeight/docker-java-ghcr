package dev.vladislav.dockerjavaghcr;

import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AppController {

	@GetMapping("/health")
	public Map<String, String> health() {
		return Map.of("status", "UP", "app", "docker-java-ghcr", "version", "1.0.0");
	}

}
