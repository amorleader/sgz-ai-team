package com.sgzmatch.models.repo;

import com.sgzmatch.models.entity.TeamRecommendationResult;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TeamRecommendationResultRepository extends JpaRepository<TeamRecommendationResult, Long> {
    List<TeamRecommendationResult> findByRecommendationIdOrderByRankNoAsc(Long recommendationId);
}
