package com.sgzmatch.models.mapper;

import com.sgzmatch.models.entity.HeroRecord;
import com.sgzmatch.models.entity.TacticRecord;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class RosterMapper {

    public HeroRecord toHero(Long userId, Map<String, Object> payload) {
        HeroRecord hero = new HeroRecord();
        hero.setUserId(userId);
        hero.setHeroName(String.valueOf(payload.getOrDefault("heroName", "未知武将")));
        hero.setFaction(String.valueOf(payload.getOrDefault("faction", "未知阵营")));
        Object redStar = payload.get("redStarLevel");
        hero.setRedStarLevel(redStar == null ? 0 : Integer.parseInt(String.valueOf(redStar)));
        Object confidence = payload.get("confidence");
        hero.setConfidenceScore(confidence == null ? 0.95d : Double.parseDouble(String.valueOf(confidence)));
        return hero;
    }

    public TacticRecord toTactic(Long userId, Map<String, Object> payload) {
        TacticRecord tactic = new TacticRecord();
        tactic.setUserId(userId);
        tactic.setTacticName(String.valueOf(payload.getOrDefault("tacticName", "未知战法")));
        tactic.setTacticType(String.valueOf(payload.getOrDefault("tacticType", "普通")));
        Object confidence = payload.get("confidence");
        tactic.setConfidenceScore(confidence == null ? 0.95d : Double.parseDouble(String.valueOf(confidence)));
        return tactic;
    }
}
