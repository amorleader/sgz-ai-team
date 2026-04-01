package com.sgzmatch.models.repo;

import com.sgzmatch.models.entity.GameScript;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GameScriptRepository extends JpaRepository<GameScript, Long> {
    Optional<GameScript> findByScriptCode(String scriptCode);
}
