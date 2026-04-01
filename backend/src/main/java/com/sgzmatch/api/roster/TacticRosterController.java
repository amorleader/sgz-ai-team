package com.sgzmatch.api.roster;

import com.sgzmatch.api.common.ApiResponse;
import com.sgzmatch.config.CurrentUser;
import com.sgzmatch.models.entity.TacticRecord;
import com.sgzmatch.models.repo.TacticRecordRepository;
import com.sgzmatch.services.auth.UserAccountService;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/roster/tactics")
public class TacticRosterController {

    private final TacticRecordRepository tacticRecordRepository;
    private final UserAccountService userAccountService;

    public TacticRosterController(TacticRecordRepository tacticRecordRepository, UserAccountService userAccountService) {
        this.tacticRecordRepository = tacticRecordRepository;
        this.userAccountService = userAccountService;
    }

    @GetMapping
    public ApiResponse<Map<String, Object>> list(@RequestParam(required = false) String keyword,
                                                 @RequestParam(required = false) String tacticType) {
        Long userId = userAccountService.getCurrentUserId(CurrentUser.username());
        List<TacticRecord> records = tacticRecordRepository.findByUserId(userId);
        if (keyword != null && !keyword.isBlank()) {
            records = records.stream().filter(x -> x.getTacticName().contains(keyword)).toList();
        }
        if (tacticType != null && !tacticType.isBlank()) {
            records = records.stream().filter(x -> tacticType.equals(normalizeTacticType(x.getTacticType()))).toList();
        }
        return ApiResponse.ok(Map.of("items", records));
    }

    @PutMapping
    public ApiResponse<Map<String, Object>> upsert(@RequestBody Map<String, List<Map<String, Object>>> request) {
        Long userId = userAccountService.getCurrentUserId(CurrentUser.username());
        List<Map<String, Object>> items = request.getOrDefault("items", List.of());
        for (Map<String, Object> item : items) {
            String tacticName = String.valueOf(item.getOrDefault("tacticName", "")).trim();
            if (tacticName.isEmpty()) {
                continue;
            }
            tacticRecordRepository.upsertByUserAndTacticName(
                userId,
                tacticName,
                normalizeTacticType(String.valueOf(item.getOrDefault("tacticType", "主动"))),
                1.0
            );
        }
        return ApiResponse.ok(Map.of("updated", items.size()));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Map<String, Object>> deleteOne(@PathVariable Long id) {
        Long userId = userAccountService.getCurrentUserId(CurrentUser.username());
        long deleted = tacticRecordRepository.deleteByIdAndUserId(id, userId);
        return ApiResponse.ok(Map.of("deleted", deleted));
    }

    @PostMapping("/batch-delete")
    public ApiResponse<Map<String, Object>> batchDelete(@RequestBody Map<String, List<Long>> request) {
        Long userId = userAccountService.getCurrentUserId(CurrentUser.username());
        List<Long> ids = request.getOrDefault("ids", List.of()).stream().filter(x -> x != null && x > 0).toList();
        long deleted = ids.isEmpty() ? 0 : tacticRecordRepository.deleteByUserIdAndIdIn(userId, ids);
        return ApiResponse.ok(Map.of("deleted", deleted));
    }

    @DeleteMapping
    public ApiResponse<Map<String, Object>> clearAll() {
        Long userId = userAccountService.getCurrentUserId(CurrentUser.username());
        int deleted = tacticRecordRepository.deleteAllByUserId(userId);
        return ApiResponse.ok(Map.of("deleted", deleted));
    }

    private String normalizeTacticType(String value) {
        String text = value == null ? "" : value.trim();
        if (text.contains("指挥")) {
            return "指挥";
        }
        if (text.contains("主动")) {
            return "主动";
        }
        if (text.contains("被动")) {
            return "被动";
        }
        if (text.contains("兵种")) {
            return "兵种";
        }
        return "主动";
    }
}
