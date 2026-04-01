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
    public ApiResponse<Map<String, Object>> list(@RequestParam(required = false) String keyword) {
        Long userId = userAccountService.getCurrentUserId(CurrentUser.username());
        List<TacticRecord> records = tacticRecordRepository.findByUserId(userId);
        if (keyword != null && !keyword.isBlank()) {
            records = records.stream().filter(x -> x.getTacticName().contains(keyword)).toList();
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
                String.valueOf(item.getOrDefault("tacticType", "普通")),
                1.0
            );
        }
        return ApiResponse.ok(Map.of("updated", items.size()));
    }
}
