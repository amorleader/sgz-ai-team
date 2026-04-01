package com.sgzmatch.models.repo;

import com.sgzmatch.models.entity.TacticRecord;
import java.util.List;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface TacticRecordRepository extends JpaRepository<TacticRecord, Long> {
    List<TacticRecord> findByUserId(Long userId);

  long deleteByIdAndUserId(Long id, Long userId);

  long deleteByUserIdAndIdIn(Long userId, List<Long> ids);

  @Modifying
  @Transactional
  @Query("DELETE FROM TacticRecord t WHERE t.userId = :userId")
  int deleteAllByUserId(@Param("userId") Long userId);

    @Modifying
    @Transactional
    @Query(value = """
        INSERT INTO tactic_record (user_id, tactic_name, tactic_type, confidence_score, created_at, updated_at)
        VALUES (:userId, :tacticName, :tacticType, :confidenceScore, NOW(), NOW())
        ON CONFLICT (user_id, tactic_name)
        DO UPDATE SET
          tactic_type = EXCLUDED.tactic_type,
          confidence_score = EXCLUDED.confidence_score,
          updated_at = NOW()
        """, nativeQuery = true)
    void upsertByUserAndTacticName(@Param("userId") Long userId,
                                   @Param("tacticName") String tacticName,
                                   @Param("tacticType") String tacticType,
                                   @Param("confidenceScore") Double confidenceScore);
}
