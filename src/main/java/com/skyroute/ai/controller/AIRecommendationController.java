
package com.skyroute.ai.controller;

import com.skyroute.ai.dto.AIRecommendationRequest;
import com.skyroute.ai.service.AIRecommendationService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai")
@CrossOrigin(origins = "http://localhost:5173")
public class AIRecommendationController {

    private final AIRecommendationService aiRecommendationService;

    public AIRecommendationController(
            AIRecommendationService aiRecommendationService) {
        this.aiRecommendationService = aiRecommendationService;
    }

    @PostMapping("/recommendations")
    public String getRecommendations(
            @RequestBody AIRecommendationRequest request) {

        return aiRecommendationService.getRecommendations(request);
    }
}