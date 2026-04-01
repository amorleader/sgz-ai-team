package com.sgzmatch.models.repo;

import com.sgzmatch.models.entity.HeroRecord;
import java.util.List;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface HeroRecordRepository extends JpaRepository<HeroRecord, Long> {
    List<HeroRecord> findByUserId(Long userId);

    @Modifying
    @Transactional
    @Query(value = """
        INSERT INTO hero_record (user_id, hero_name, faction, red_star_level, confidence_score, created_at, updated_at)
        VALUES (:userId, :heroName, :faction, :redStarLevel, :confidenceScore, NOW(), NOW())
        ON CONFLICT (user_id, hero_name)
        DO UPDATE SET
          faction = EXCLUDED.faction,
          red_star_level = EXCLUDED.red_star_level,
          confidence_score = EXCLUDED.confidence_score,
          updated_at = NOW()
        """, nativeQuery = true)
    void upsertByUserAndHeroName(@Param("userId") Long userId,
                                 @Param("heroName") String heroName,
                                 @Param("faction") String faction,
                                 @Param("redStarLevel") Integer redStarLevel,
                                 @Param("confidenceScore") Double confidenceScore);
}
