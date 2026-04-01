package com.sgzmatch.models.repo;

import com.sgzmatch.models.entity.TeamRecommendation;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TeamRecommendationRepository extends JpaRepository<TeamRecommendation, Long> {
    List<TeamRecommendation> findByUserIdOrderByIdDesc(Long userId);
}
