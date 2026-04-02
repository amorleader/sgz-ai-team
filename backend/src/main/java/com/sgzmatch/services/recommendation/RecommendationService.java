package com.sgzmatch.services.recommendation;

import com.sgzmatch.integration.openai.OpenAiClient;
import com.sgzmatch.models.entity.HeroBase;
import com.sgzmatch.models.entity.GameScript;
import com.sgzmatch.models.entity.HeroRecord;
import com.sgzmatch.models.entity.TacticBase;
import com.sgzmatch.models.entity.TacticRecord;
import com.sgzmatch.models.entity.TeamRecommendation;
import com.sgzmatch.models.repo.GameScriptRepository;
import com.sgzmatch.models.repo.HeroBaseRepository;
import com.sgzmatch.models.repo.HeroRecordRepository;
import com.sgzmatch.models.repo.TacticBaseRepository;
import com.sgzmatch.models.repo.TacticRecordRepository;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class RecommendationService {

    private static final Logger log = LoggerFactory.getLogger(RecommendationService.class);

    private final OpenAiClient openAiClient;
    private final GameScriptRepository gameScriptRepository;
    private final HeroRecordRepository heroRecordRepository;
    private final TacticRecordRepository tacticRecordRepository;
    private final HeroBaseRepository heroBaseRepository;
    private final TacticBaseRepository tacticBaseRepository;

    public RecommendationService(OpenAiClient openAiClient,
                                 GameScriptRepository gameScriptRepository,
                                 HeroRecordRepository heroRecordRepository,
                                 TacticRecordRepository tacticRecordRepository,
                                 HeroBaseRepository heroBaseRepository,
                                 TacticBaseRepository tacticBaseRepository) {
        this.openAiClient = openAiClient;
        this.gameScriptRepository = gameScriptRepository;
        this.heroRecordRepository = heroRecordRepository;
        this.tacticRecordRepository = tacticRecordRepository;
        this.heroBaseRepository = heroBaseRepository;
        this.tacticBaseRepository = tacticBaseRepository;
    }

    public List<String> generateChunks(Map<String, Object> context) {
        try {
            return openAiClient.generateRecommendationChunks(context);
        } catch (Exception ex) {
            log.warn("Recommendation generation failed, fallback used: {}", ex.getMessage());
            String script = String.valueOf(context.getOrDefault("scriptName", "未知剧本"));
            String scenario = String.valueOf(context.getOrDefault("scenarioType", "OPENING"));
            return List.of(
                "AI服务调用失败，已返回保底方案。\n",
                "剧本：" + script + "，场景：" + scenario + "\n"
                    + "阵容队伍：关羽 / 张飞 / 赵云\n"
                    + "战法搭配：威谋靡亢、箕形阵、盛气凌敌、横扫千军、破阵摧坚、所向披靡\n"
                    + "兵书配置：后发先至、鬼谋、将威\n"
                    + "属性加点：主将速度优先，副将武力优先\n"
                    + "阵容思路：以稳定控制与爆发压制为核心。\n"
            );
        }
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
        // Enrich heroes with official base data
        List<String> heroNames = heroes.stream().map(HeroRecord::getHeroName).toList();
        Map<String, HeroBase> baseMap = heroBaseRepository.findByNameIn(heroNames).stream()
                .collect(Collectors.toMap(HeroBase::getName, b -> b));
        context.put("heroes", heroes.stream().map(h -> {
            Map<String, Object> info = new HashMap<>();
            info.put("heroName", h.getHeroName());
            info.put("faction", h.getFaction() == null ? "未知" : h.getFaction());
            info.put("redStarLevel", h.getRedStarLevel() == null ? 0 : h.getRedStarLevel());
            HeroBase base = baseMap.get(h.getHeroName());
            if (base != null) {
                info.put("camp", base.getCamp());
                info.put("armsType", base.getArmsType());
                info.put("armsAdapt", base.getArmsAdapt());
                info.put("uniqueTactic", base.getUniqueTactic());
                info.put("uniqueTacticType", base.getUniqueTacticType());
                info.put("fateGroup", base.getFateGroup());
                info.put("fateMembers", base.getFateMembers());
                info.put("position", base.getPosition());
            }
            return info;
        }).toList());

        // Enrich tactics with official base data
        List<String> tacticNames = tactics.stream().map(TacticRecord::getTacticName).toList();
        Map<String, TacticBase> tacticBaseMap = tacticBaseRepository.findByTacticNameIn(tacticNames).stream()
                .collect(Collectors.toMap(TacticBase::getTacticName, t -> t));
        context.put("tactics", tactics.stream().map(t -> Map.of(
                "tacticName", t.getTacticName(),
                "tacticType", t.getTacticType() == null ? "主动" : t.getTacticType(),
                "effectType", tacticBaseMap.containsKey(t.getTacticName())
                    ? tacticBaseMap.get(t.getTacticName()).getEffectType() : "",
                "description", tacticBaseMap.containsKey(t.getTacticName())
                    ? tacticBaseMap.get(t.getTacticName()).getDescription() : ""
            )).toList());
        return context;
    }
}
