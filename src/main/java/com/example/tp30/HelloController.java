package com.example.tp30;

import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HelloController {
    @GetMapping("/")
    public Map<String, String> home() {
        return Map.of("service", "TP30 CI/CD demo", "message", "Spring Boot deployed by Jenkins and Docker");
    }
}
