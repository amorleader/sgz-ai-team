package com.sgzmatch.services.recommendation;

import com.sgzmatch.integration.openai.OpenAiClient;
import com.sgzmatch.models.entity.GameScript;
import com.sgzmatch.models.entity.HeroRecord;
import com.sgzmatch.models.entity.TacticRecord;
import com.sgzmatch.models.entity.TeamRecommendation;
import com.sgzmatch.models.repo.GameScriptRepository;
import com.sgzmatch.models.repo.HeroRecordRepository;
import com.sgzmatch.models.repo.TacticRecordRepository;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class RecommendationService {

    private final OpenAiClient openAiClient;
    private final GameScriptRepository gameScriptRepository;
    private final HeroRecordRepository heroRecordRepository;
    private final TacticRecordRepository tacticRecordRepository;

    public RecommendationService(OpenAiClient openAiClient,
                                 GameScriptRepository gameScriptRepository,
                                 HeroRecordRepository heroRecordRepository,
                                 TacticRecordRepository tacticRecordRepository) {
        this.openAiClient = openAiClient;
        this.gameScriptRepository = gameScriptRepository;
        this.heroRecordRepository = heroRecordRepository;
        this.tacticRecordRepository = tacticRecordRepository;
    }

    public List<String> generateChunks(Map<String, Object> context) {
        return openAiClient.generateRecommendationChunks(context);
    }

    public Map<String, Object> buildContext(Long userId, TeamRecommendation recommendation, boolean preferHighRedStars) {
        GameScript script = gameScriptRepository.findById(recommendation.getScriptId())
            .orElseThrow(() -> new IllegalArgumentException("script not found"));

        List<HeroRecord> heroes = heroRecordRepository.findByUserId(userId).stream()
            .sorted(Comparator.comparing((HeroRecord h) -> h.getRedStarLevel() == null ? 0 : h.getRedStarLevel()).reversed())
            .toList();
        List<TacticRecord> tactics = tacticRecordRepository.findByUserId(userId);

        Map<String, Object> context = new HashMap<>();
        context.put("scriptCode", script.getScriptCode());
        context.put("scriptName", script.getScriptName());
        context.put("scenarioType", recommendation.getScenarioType());
        context.put("preferHighRedStars", preferHighRedStars);
        context.put("recommendationRequirements", List.of("阵容队伍", "战法搭配", "兵书配置", "属性加点", "阵容思路"));
        context.put("heroes", heroes.stream().map(h -> Map.of(
            "heroName", h.getHeroName(),
            "faction", h.getFaction() == null ? "未知" : h.getFaction(),
            "redStarLevel", h.getRedStarLevel() == null ? 0 : h.getRedStarLevel()
        )).toList());
        context.put("tactics", tactics.stream().map(t -> Map.of(
            "tacticName", t.getTacticName(),
            "tacticType", t.getTacticType() == null ? "主动" : t.getTacticType()
        )).toList());
        return context;
    }
}
