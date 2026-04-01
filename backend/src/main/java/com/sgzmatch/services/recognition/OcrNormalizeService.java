package com.sgzmatch.services.recognition;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class OcrNormalizeService {

    private final SgzDictionaryService dictionaryService;

    public OcrNormalizeService(SgzDictionaryService dictionaryService) {
        this.dictionaryService = dictionaryService;
    }

    public Map<String, Object> normalize(String category, Map<String, Object> ocrPayload) {
        Map<String, Object> normalized = new HashMap<>(ocrPayload);
        normalized.put("category", category);
        if ("HERO".equals(category)) {
            String fixed = dictionaryService.normalizeHeroName(String.valueOf(ocrPayload.getOrDefault("heroNameRaw", "")));
            int star = dictionaryService.normalizeStarLevel(String.valueOf(ocrPayload.getOrDefault("starRaw", "")));
            normalized.put("heroName", fixed == null ? "未知武将" : fixed);
            normalized.put("redStarLevel", star);
            normalized.put("redStarText", dictionaryService.formatStars(star));
        } else {
            normalized.putIfAbsent("tacticName", "未知战法");
        }
        return normalized;
    }

    public List<Map<String, Object>> normalizeHeroBatch(List<Map<String, Object>> ocrRows) {
        List<Map<String, Object>> out = new ArrayList<>();
        for (Map<String, Object> row : ocrRows) {
            double confidence = Double.parseDouble(String.valueOf(row.getOrDefault("confidence", 0.0)));
            if (confidence < 0.55d) {
                continue;
            }
            String fixed = dictionaryService.normalizeHeroName(String.valueOf(row.getOrDefault("heroNameRaw", "")));
            if (fixed == null || fixed.isBlank()) {
                continue;
            }
            int star = dictionaryService.normalizeStarLevel(String.valueOf(row.getOrDefault("starRaw", "")));
            Map<String, Object> normalized = new HashMap<>();
            normalized.put("heroName", fixed);
            normalized.put("redStarLevel", star);
            normalized.put("redStarText", dictionaryService.formatStars(star));
            normalized.put("faction", "未知阵营");
            normalized.put("confidence", confidence);
            out.add(normalized);
        }
        return out;
    }
}
