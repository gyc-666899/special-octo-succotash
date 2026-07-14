package com.counselor.controller;

import com.counselor.dto.Result;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
public class HealthController {
    @Value("${spring.datasource.url}")
    private String datasourceUrl;

    @GetMapping("/health")
    public Result<Map<String, Object>> health() {
        Map<String, Object> data = new HashMap<>();
        data.put("status", "UP");
        data.put("time", LocalDateTime.now());
        data.put("database", datasourceUrl.contains("mysql") ? "mysql" : "embedded");
        data.put("service", "counselor-backend");
        return Result.ok(data);
    }
}
