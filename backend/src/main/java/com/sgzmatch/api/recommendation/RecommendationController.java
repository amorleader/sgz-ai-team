package com.sgzmatch.api.recommendation;

import com.sgzmatch.api.common.ApiResponse;
import com.sgzmatch.config.CurrentUser;
import com.sgzmatch.models.entity.GameScript;
import com.sgzmatch.models.entity.TeamRecommendation;
import com.sgzmatch.models.repo.GameScriptRepository;
import com.sgzmatch.services.auth.UserAccountService;
import com.sgzmatch.services.recommendation.RecommendationPersistenceService;
import jakarta.validation.constraints.NotBlank;
import java.util.Map;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/recommendations")
@Validated
public class RecommendationController {

    private final RecommendationPersistenceService recommendationPersistenceService;
    private final GameScriptRepository gameScriptRepository;
    private final UserAccountService userAccountService;

    public RecommendationController(RecommendationPersistenceService recommendationPersistenceService,
                                    GameScriptRepository gameScriptRepository,
                                    UserAccountService userAccountService) {
        this.recommendationPersistenceService = recommendationPersistenceService;
        this.gameScriptRepository = gameScriptRepository;
        this.userAccountService = userAccountService;
    }

    @PostMapping
    public ApiResponse<Map<String, Object>> create(@RequestBody RecommendationRequest request) {
        Long userId = userAccountService.getCurrentUserId(CurrentUser.username());
        GameScript script = gameScriptRepository.findByScriptCode(request.scriptCode())
            .orElseThrow(() -> new IllegalArgumentException("script not found"));
        TeamRecommendation recommendation = recommendationPersistenceService.create(userId, script.getId(), request.scenarioType());
        boolean preferHighRedStars = Boolean.TRUE.equals(request.preferHighRedStars());
        return ApiResponse.ok(Map.of(
            "recommendationId", recommendation.getId(),
            "streamPath", "/api/v1/recommendations/" + recommendation.getId() + "/stream?preferHighRedStars=" + preferHighRedStars
        ));
    }

    public record RecommendationRequest(@NotBlank String scriptCode,
                                        @NotBlank String scenarioType,
                                        Map<String, Object> enemyHints,
                                        Boolean preferHighRedStars) { }
}
