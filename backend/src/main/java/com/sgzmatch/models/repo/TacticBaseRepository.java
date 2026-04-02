package com.sgzmatch.models.repo;

import com.sgzmatch.models.entity.TacticBase;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TacticBaseRepository extends JpaRepository<TacticBase, Long> {

    Optional<TacticBase> findByTacticName(String tacticName);

    List<TacticBase> findByTacticNameIn(List<String> names);
}
