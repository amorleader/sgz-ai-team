package com.sgzmatch.models.repo;

import com.sgzmatch.models.entity.RecognitionTask;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RecognitionTaskRepository extends JpaRepository<RecognitionTask, Long> {
}
