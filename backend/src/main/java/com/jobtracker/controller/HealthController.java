package com.jobtracker.controller;

import com.jobtracker.repository.JobApplicationRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
public class HealthController {

    private final JobApplicationRepository repository;

    public HealthController(JobApplicationRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/")
    public Map<String, Object> root() {
        Map<String, Object> info = new LinkedHashMap<>();
        info.put("service", "Job Application Tracker API");
        info.put("status", "UP");
        info.put("health", "/api/health");
        info.put("applications", "/api/applications");
        return info;
    }

    @GetMapping("/api/health")
    public ResponseEntity<Map<String, Object>> health() {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("service", "job-tracker-backend");
        body.put("timestamp", Instant.now().toString());
        try {
            long count = repository.count();
            body.put("status", "UP");
            body.put("database", "CONNECTED");
            body.put("applicationCount", count);
            return ResponseEntity.ok(body);
        } catch (Exception ex) {
            body.put("status", "DOWN");
            body.put("database", "DISCONNECTED");
            body.put("error", ex.getMessage());
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(body);
        }
    }
}
