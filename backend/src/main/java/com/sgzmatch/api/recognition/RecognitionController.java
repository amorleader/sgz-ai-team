package com.sgzmatch.api.recognition;

import com.sgzmatch.api.common.ApiResponse;
import com.sgzmatch.config.CurrentUser;
import com.sgzmatch.integration.ocr.LlmVisionOcrClient;
import com.sgzmatch.models.entity.*;
import com.sgzmatch.models.mapper.RosterMapper;
import com.sgzmatch.models.repo.*;
import com.sgzmatch.services.auth.UserAccountService;
import com.sgzmatch.services.recognition.OcrNormalizeService;
import java.util.*;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/recognition")
@Validated
public class RecognitionController {

    private final RecognitionTaskRepository recognitionTaskRepository;
    private final ScreenshotAssetRepository screenshotAssetRepository;
    private final HeroRecordRepository heroRecordRepository;
    private final TacticRecordRepository tacticRecordRepository;
    private final UserAccountService userAccountService;
    private final LlmVisionOcrClient llmVisionOcrClient;
    private final OcrNormalizeService ocrNormalizeService;
    private final RosterMapper rosterMapper;

    public RecognitionController(RecognitionTaskRepository recognitionTaskRepository,
                                 ScreenshotAssetRepository screenshotAssetRepository,
                                 HeroRecordRepository heroRecordRepository,
                                 TacticRecordRepository tacticRecordRepository,
                                 UserAccountService userAccountService,
                                 LlmVisionOcrClient llmVisionOcrClient,
                                 OcrNormalizeService ocrNormalizeService,
                                 RosterMapper rosterMapper) {
        this.recognitionTaskRepository = recognitionTaskRepository;
        this.screenshotAssetRepository = screenshotAssetRepository;
        this.heroRecordRepository = heroRecordRepository;
        this.tacticRecordRepository = tacticRecordRepository;
        this.userAccountService = userAccountService;
        this.llmVisionOcrClient = llmVisionOcrClient;
        this.ocrNormalizeService = ocrNormalizeService;
        this.rosterMapper = rosterMapper;
    }

    @PostMapping("/tasks")
    public ApiResponse<Map<String, Object>> start(@RequestBody RecognitionStartRequest request) {
        if (!"HERO".equals(request.category()) && !"TACTIC".equals(request.category())) {
            throw new IllegalArgumentException("category must be HERO or TACTIC");
        }
        List<Long> screenshotIds = request.resolvedScreenshotIds();
        if (screenshotIds.isEmpty()) {
            throw new IllegalArgumentException("screenshotId is required");
        }
        Long userId = userAccountService.getCurrentUserId(CurrentUser.username());
        RecognitionTask task = new RecognitionTask();
        task.setUserId(userId);
        task.setCategory(request.category());
        task.setStatus("RUNNING");
        task.setTotalCount(screenshotIds.size());
        task = recognitionTaskRepository.save(task);

        List<Map<String, Object>> items = new ArrayList<>();
        int success = 0;
        int failed = 0;
        for (Long screenshotId : screenshotIds) {
            try {
                ScreenshotAsset asset = screenshotAssetRepository.findById(screenshotId)
                    .orElseThrow(() -> new IllegalArgumentException("screenshot not found: " + screenshotId));
                if ("HERO".equals(request.category())) {
                    List<Map<String, Object>> rawBlocks = llmVisionOcrClient.recognizeHeroes(asset.getStorageUrl());
                    List<Map<String, Object>> normalizedBlocks = ocrNormalizeService.normalizeHeroBatch(rawBlocks);
                    for (Map<String, Object> normalized : normalizedBlocks) {
                        HeroRecord hero = rosterMapper.toHero(userId, normalized);
                        heroRecordRepository.upsertByUserAndHeroName(
                            hero.getUserId(),
                            hero.getHeroName(),
                            hero.getFaction(),
                            hero.getRedStarLevel(),
                            hero.getConfidenceScore()
                        );
                    }
                    items.add(Map.of(
                        "screenshotId", screenshotId,
                        "status", "SUCCESS",
                        "recognizedCount", normalizedBlocks.size(),
                        "normalizedPayload", normalizedBlocks
                    ));
                } else {
                    List<Map<String, Object>> rawTactics = llmVisionOcrClient.recognizeTactics(asset.getStorageUrl());
                    List<Map<String, Object>> normalizedTactics = new ArrayList<>();
                    for (Map<String, Object> raw : rawTactics) {
                        Map<String, Object> normalized = ocrNormalizeService.normalize(request.category(), raw);
                        TacticRecord tactic = rosterMapper.toTactic(userId, normalized);
                        tacticRecordRepository.upsertByUserAndTacticName(
                            tactic.getUserId(),
                            tactic.getTacticName(),
                            tactic.getTacticType(),
                            tactic.getConfidenceScore()
                        );
                        normalizedTactics.add(normalized);
                    }
                    items.add(Map.of(
                        "screenshotId", screenshotId,
                        "status", "SUCCESS",
                        "recognizedCount", normalizedTactics.size(),
                        "normalizedPayload", normalizedTactics
                    ));
                }
                success++;
            } catch (Exception ex) {
                items.add(Map.of(
                    "screenshotId", screenshotId,
                    "status", "FAILED",
                    "error", ex.getMessage()
                ));
                failed++;
            }
        }
        task.setSuccessCount(success);
        task.setFailedCount(failed);
        task.setStatus(failed == 0 ? "SUCCESS" : (success > 0 ? "PARTIAL_SUCCESS" : "FAILED"));
        recognitionTaskRepository.save(task);

        return ApiResponse.ok(Map.of(
            "taskId", task.getId(),
            "status", task.getStatus(),
            "successCount", task.getSuccessCount(),
            "failedCount", task.getFailedCount(),
            "items", items
        ));
    }

    @GetMapping("/tasks/{taskId}")
    public ApiResponse<RecognitionTask> detail(@PathVariable Long taskId) {
        RecognitionTask task = recognitionTaskRepository.findById(taskId)
            .orElseThrow(() -> new IllegalArgumentException("task not found"));
        return ApiResponse.ok(task);
    }

    public record RecognitionStartRequest(String category,
                                          List<Long> screenshotIds,
                                          Long screenshotId,
                                          Long assetId) {
        public List<Long> resolvedScreenshotIds() {
            List<Long> out = new ArrayList<>();
            if (screenshotIds != null) {
                for (Long id : screenshotIds) {
                    if (id != null && !out.contains(id)) {
                        out.add(id);
                    }
                }
            }
            if (screenshotId != null && !out.contains(screenshotId)) {
                out.add(screenshotId);
            }
            if (assetId != null && !out.contains(assetId)) {
                out.add(assetId);
            }
            return out;
        }
    }
}
