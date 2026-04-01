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
            String heroNameInput = String.valueOf(ocrPayload.getOrDefault("heroName", ocrPayload.getOrDefault("heroNameRaw", "")));
            String fixed = dictionaryService.normalizeHeroName(heroNameInput);
            int star = parseStarLevel(ocrPayload);
            String faction = normalizeFaction(String.valueOf(ocrPayload.getOrDefault("faction", "未知阵营")));
            normalized.put("heroName", fixed == null ? "未知武将" : fixed);
            normalized.put("redStarLevel", star);
            normalized.put("redStarText", dictionaryService.formatStars(star));
            normalized.put("faction", faction);
        } else {
            String tacticName = String.valueOf(ocrPayload.getOrDefault("tacticName", "")).trim();
            normalized.put("tacticName", tacticName.isBlank() ? "未知战法" : tacticName);
            normalized.put("tacticType", normalizeTacticType(String.valueOf(ocrPayload.getOrDefault("tacticType", "主动"))));
        }
        return normalized;
    }

    public List<Map<String, Object>> normalizeHeroBatch(List<Map<String, Object>> ocrRows) {
        List<Map<String, Object>> out = new ArrayList<>();
        for (Map<String, Object> row : ocrRows) {
            double confidence = parseConfidence(row.get("confidence"));
            String heroNameInput = String.valueOf(row.getOrDefault("heroName", row.getOrDefault("heroNameRaw", "")));
            String fixed = dictionaryService.normalizeHeroName(heroNameInput);
            if (fixed == null || fixed.isBlank()) {
                continue;
            }
            int star = parseStarLevel(row);
            Map<String, Object> normalized = new HashMap<>();
            normalized.put("heroName", fixed);
            normalized.put("redStarLevel", star);
            normalized.put("redStarText", dictionaryService.formatStars(star));
            normalized.put("faction", normalizeFaction(String.valueOf(row.getOrDefault("faction", "未知阵营"))));
            normalized.put("confidence", confidence);
            out.add(normalized);
        }
        return out;
    }

    private int parseStarLevel(Map<String, Object> payload) {
        Object level = payload.get("redStarLevel");
        if (level != null) {
            try {
                int parsed = Integer.parseInt(String.valueOf(level));
                return Math.max(0, Math.min(5, parsed));
            } catch (NumberFormatException ignored) {
                // fallback below
            }
        }
        return dictionaryService.normalizeStarLevel(String.valueOf(payload.getOrDefault("starRaw", "")));
    }

    private double parseConfidence(Object value) {
        if (value == null) {
            return 0.95d;
        }
        try {
            double parsed = Double.parseDouble(String.valueOf(value));
            if (parsed <= 0) {
                return 0.95d;
            }
            return Math.min(1.0d, parsed);
        } catch (NumberFormatException ignored) {
            return 0.95d;
        }
    }

    private String normalizeFaction(String rawFaction) {
        String value = rawFaction == null ? "" : rawFaction.trim();
        if (value.contains("魏")) {
            return "魏国";
        }
        if (value.contains("蜀")) {
            return "蜀国";
        }
        if (value.contains("吴")) {
            return "吴国";
        }
        if (value.contains("群")) {
            return "群雄";
        }
        if (value.contains("晋")) {
            return "晋";
        }
        return "未知阵营";
    }

    private String normalizeTacticType(String rawType) {
        String value = rawType == null ? "" : rawType.trim();
        if (value.contains("指挥")) {
            return "指挥";
        }
        if (value.contains("主动")) {
            return "主动";
        }
        if (value.contains("被动")) {
            return "被动";
        }
        if (value.contains("兵种")) {
            return "兵种";
        }
        return "主动";
    }
}
