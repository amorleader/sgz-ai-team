package com.sgzmatch.api.recommendation;

import com.sgzmatch.config.CurrentUser;
import com.sgzmatch.models.entity.TeamRecommendation;
import com.sgzmatch.models.repo.TeamRecommendationRepository;
import com.sgzmatch.services.auth.UserAccountService;
import com.sgzmatch.services.recommendation.RecommendationPersistenceService;
import com.sgzmatch.services.recommendation.RecommendationService;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequestMapping("/api/v1/recommendations")
public class RecommendationStreamController {

    private final TeamRecommendationRepository recommendationRepository;
    private final RecommendationService recommendationService;
    private final RecommendationPersistenceService persistenceService;
    private final UserAccountService userAccountService;

    public RecommendationStreamController(TeamRecommendationRepository recommendationRepository,
                                          RecommendationService recommendationService,
                                          RecommendationPersistenceService persistenceService,
                                          UserAccountService userAccountService) {
        this.recommendationRepository = recommendationRepository;
        this.recommendationService = recommendationService;
        this.persistenceService = persistenceService;
        this.userAccountService = userAccountService;
    }

    @GetMapping(value = "/{id}/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter stream(@PathVariable Long id,
                             @RequestParam(defaultValue = "false") boolean preferHighRedStars) {
        SseEmitter emitter = new SseEmitter(0L);
        TeamRecommendation recommendation = recommendationRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("recommendation not found"));
        Long userId = userAccountService.getCurrentUserId(CurrentUser.username());
        if (!recommendation.getUserId().equals(userId)) {
            throw new IllegalArgumentException("forbidden");
        }
        new Thread(() -> pushStream(emitter, recommendation, userId, preferHighRedStars)).start();
        return emitter;
    }

    private void pushStream(SseEmitter emitter,
                            TeamRecommendation recommendation,
                            Long userId,
                            boolean preferHighRedStars) {
        try {
            Map<String, Object> ctx = recommendationService.buildContext(userId, recommendation, preferHighRedStars);
            List<String> chunks = recommendationService.generateChunks(ctx);
            emitter.send(SseEmitter.event().name("meta").data("stream started"));
            StringBuilder summary = new StringBuilder();
            for (String chunk : chunks) {
                summary.append(chunk);
                emitter.send(SseEmitter.event().name("chunk").data(chunk));
                Thread.sleep(150);
            }
            persistenceService.saveResult(recommendation, summary.toString(), "{\"lineup\": [\"关羽\",\"张飞\",\"赵云\"]}");
            emitter.send(SseEmitter.event().name("done").data("done"));
            emitter.complete();
        } catch (IOException | InterruptedException e) {
            emitter.completeWithError(e);
        }
    }
}
