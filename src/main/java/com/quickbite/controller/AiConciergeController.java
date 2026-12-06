package com.quickbite.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.quickbite.service.AiConciergeService;

@RestController
@RequestMapping("/api/ai")
public class AiConciergeController {

    private final AiConciergeService aiConciergeService;

    public AiConciergeController(AiConciergeService aiConciergeService) {
        this.aiConciergeService = aiConciergeService;
    }

    @PostMapping("/recommend")
    public  ResponseEntity<Map<String, Object>> recommend(@RequestBody Map<String, String> payload) {
        String query = payload.getOrDefault("query", "");
        return ResponseEntity.ok(aiConciergeService.recommend(query));
    }
}