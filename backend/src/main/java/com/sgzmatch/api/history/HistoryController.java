package com.sgzmatch.api.history;

import com.sgzmatch.api.common.ApiResponse;
import com.sgzmatch.config.CurrentUser;
import com.sgzmatch.models.entity.TeamRecommendation;
import com.sgzmatch.models.entity.TeamRecommendationResult;
import com.sgzmatch.services.auth.UserAccountService;
import com.sgzmatch.services.recommendation.RecommendationPersistenceService;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/history/recommendations")
public class HistoryController {

    private final RecommendationPersistenceService persistenceService;
    private final UserAccountService userAccountService;

    public HistoryController(RecommendationPersistenceService persistenceService, UserAccountService userAccountService) {
        this.persistenceService = persistenceService;
        this.userAccountService = userAccountService;
    }

    @GetMapping
    public ApiResponse<Map<String, Object>> list(@RequestParam(required = false) String keyword,
                                                  @RequestParam(required = false) String scriptCode,
                                                  @RequestParam(required = false) String scenarioType,
                                                  @RequestParam(defaultValue = "1") int page,
                                                  @RequestParam(defaultValue = "20") int size) {
        Long userId = userAccountService.getCurrentUserId(CurrentUser.username());
        List<TeamRecommendation> items = persistenceService.listByUser(userId);
        return ApiResponse.ok(Map.of("page", page, "size", size, "total", items.size(), "items", items));
    }

    @GetMapping("/{recommendationId}/results")
    public ApiResponse<List<TeamRecommendationResult>> results(@PathVariable Long recommendationId) {
        return ApiResponse.ok(persistenceService.listResults(recommendationId));
    }
}
