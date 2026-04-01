package com.sgzmatch.services.recommendation;

import com.sgzmatch.models.entity.TeamRecommendation;
import com.sgzmatch.models.entity.TeamRecommendationResult;
import com.sgzmatch.models.repo.TeamRecommendationRepository;
import com.sgzmatch.models.repo.TeamRecommendationResultRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class RecommendationPersistenceService {

    private final TeamRecommendationRepository recommendationRepository;
    private final TeamRecommendationResultRepository resultRepository;

    public RecommendationPersistenceService(TeamRecommendationRepository recommendationRepository,
                                            TeamRecommendationResultRepository resultRepository) {
        this.recommendationRepository = recommendationRepository;
        this.resultRepository = resultRepository;
    }

    public TeamRecommendation create(Long userId, Long scriptId, String scenarioType) {
        TeamRecommendation recommendation = new TeamRecommendation();
        recommendation.setUserId(userId);
        recommendation.setScriptId(scriptId);
        recommendation.setScenarioType(scenarioType);
        recommendation.setRecommendationStatus("CREATED");
        return recommendationRepository.save(recommendation);
    }

    public void saveResult(TeamRecommendation recommendation, String summary, String lineUpPayload) {
        recommendation.setSummaryText(summary);
        recommendation.setRecommendationStatus("SUCCESS");
        recommendationRepository.save(recommendation);

        TeamRecommendationResult result = new TeamRecommendationResult();
        result.setRecommendationId(recommendation.getId());
        result.setRankNo(1);
        result.setLineupPayload(lineUpPayload);
        result.setPowerScore(95.0);
        result.setCounterAnalysis("对慢速阵容优势明显");
        result.setTacticExplanation("优先控制与稳定输出");
        resultRepository.save(result);
    }

    public List<TeamRecommendation> listByUser(Long userId) {
        return recommendationRepository.findByUserIdOrderByIdDesc(userId);
    }

    public List<TeamRecommendationResult> listResults(Long recommendationId) {
        return resultRepository.findByRecommendationIdOrderByRankNoAsc(recommendationId);
    }
}
