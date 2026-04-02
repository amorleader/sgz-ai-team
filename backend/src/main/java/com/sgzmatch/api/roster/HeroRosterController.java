package com.sgzmatch.api.roster;

import com.sgzmatch.api.common.ApiResponse;
import com.sgzmatch.config.CurrentUser;
import com.sgzmatch.models.entity.HeroBase;
import com.sgzmatch.models.entity.HeroRecord;
import com.sgzmatch.models.repo.HeroBaseRepository;
import com.sgzmatch.models.repo.HeroRecordRepository;
import com.sgzmatch.services.auth.UserAccountService;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/roster/heroes")
public class HeroRosterController {

    private final HeroRecordRepository heroRecordRepository;
    private final UserAccountService userAccountService;
    private final HeroBaseRepository heroBaseRepository;

    public HeroRosterController(HeroRecordRepository heroRecordRepository, UserAccountService userAccountService,
                                HeroBaseRepository heroBaseRepository) {
        this.heroRecordRepository = heroRecordRepository;
        this.userAccountService = userAccountService;
        this.heroBaseRepository = heroBaseRepository;
    }

    @GetMapping
    public ApiResponse<Map<String, Object>> list(@RequestParam(required = false) String keyword,
                                                 @RequestParam(required = false) String faction) {
        Long userId = userAccountService.getCurrentUserId(CurrentUser.username());
        List<HeroRecord> records = heroRecordRepository.findByUserId(userId);
        if (keyword != null && !keyword.isBlank()) {
            records = records.stream().filter(x -> x.getHeroName().contains(keyword)).toList();
        }
        if (faction != null && !faction.isBlank()) {
            String normalizedFaction = normalizeFaction(faction);
            records = records.stream().filter(x -> normalizedFaction.equals(normalizeFaction(x.getFaction()))).toList();
        }
        List<String> names = records.stream().map(HeroRecord::getHeroName).toList();
        Map<String, HeroBase> baseMap = heroBaseRepository.findByNameIn(names).stream()
                .collect(Collectors.toMap(HeroBase::getName, b -> b));
        List<Map<String, Object>> enriched = records.stream().map(r -> {
            Map<String, Object> item = new java.util.LinkedHashMap<>();
            item.put("id", r.getId());
            item.put("heroName", r.getHeroName());
            item.put("faction", r.getFaction());
            item.put("redStarLevel", r.getRedStarLevel());
            HeroBase base = baseMap.get(r.getHeroName());
            if (base != null) {
                item.put("camp", base.getCamp());
                item.put("armsType", base.getArmsType());
                item.put("armsAdapt", base.getArmsAdapt());
                item.put("uniqueTactic", base.getUniqueTactic());
                item.put("uniqueTacticType", base.getUniqueTacticType());
                item.put("fateGroup", base.getFateGroup());
                item.put("fateMembers", base.getFateMembers());
                item.put("position", base.getPosition());
            }
            return item;
        }).toList();
        return ApiResponse.ok(Map.of("items", enriched));
    }

    @PutMapping
    public ApiResponse<Map<String, Object>> upsert(@RequestBody Map<String, List<Map<String, Object>>> request) {
        Long userId = userAccountService.getCurrentUserId(CurrentUser.username());
        List<Map<String, Object>> items = request.getOrDefault("items", List.of());
        for (Map<String, Object> item : items) {
            String heroName = String.valueOf(item.getOrDefault("heroName", "")).trim();
            if (heroName.isEmpty()) {
                continue;
            }
            heroRecordRepository.upsertByUserAndHeroName(
                userId,
                heroName,
                String.valueOf(item.getOrDefault("faction", "未知")),
                Integer.parseInt(String.valueOf(item.getOrDefault("redStarLevel", 0))),
                1.0
            );
        }
        return ApiResponse.ok(Map.of("updated", items.size()));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Map<String, Object>> deleteOne(@PathVariable Long id) {
        Long userId = userAccountService.getCurrentUserId(CurrentUser.username());
        long deleted = heroRecordRepository.deleteByIdAndUserId(id, userId);
        return ApiResponse.ok(Map.of("deleted", deleted));
    }

    @PostMapping("/batch-delete")
    public ApiResponse<Map<String, Object>> batchDelete(@RequestBody Map<String, List<Long>> request) {
        Long userId = userAccountService.getCurrentUserId(CurrentUser.username());
        List<Long> ids = request.getOrDefault("ids", List.of()).stream().filter(x -> x != null && x > 0).toList();
        long deleted = ids.isEmpty() ? 0 : heroRecordRepository.deleteByUserIdAndIdIn(userId, ids);
        return ApiResponse.ok(Map.of("deleted", deleted));
    }

    @DeleteMapping
    public ApiResponse<Map<String, Object>> clearAll() {
        Long userId = userAccountService.getCurrentUserId(CurrentUser.username());
        int deleted = heroRecordRepository.deleteAllByUserId(userId);
        return ApiResponse.ok(Map.of("deleted", deleted));
    }

    private String normalizeFaction(String value) {
        String text = value == null ? "" : value.trim();
        if (text.contains("蜀")) {
            return "蜀国";
        }
        if (text.contains("魏")) {
            return "魏国";
        }
        if (text.contains("吴")) {
            return "吴国";
        }
        if (text.contains("群")) {
            return "群雄";
        }
        return text;
    }
}
