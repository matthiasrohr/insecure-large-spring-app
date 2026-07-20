package com.example.appsecverificationtarget.serverside;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@RestController
@RequestMapping("/api/integration")
public class IntegrationController {

    private final RestTemplate restTemplate;

    public IntegrationController(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @GetMapping("/fetch")
    public Map<String, Object> fetch(@RequestParam String url) {
        String body = restTemplate.getForObject(url, String.class);
        String response = body == null ? "" : body.substring(0, Math.min(body.length(), 2000));
        return Map.of(
                "url", url,
                "body", response
        );
    }
}
