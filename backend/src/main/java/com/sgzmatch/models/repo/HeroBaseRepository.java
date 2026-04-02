package com.sgzmatch.models.repo;

import com.sgzmatch.models.entity.HeroBase;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface HeroBaseRepository extends JpaRepository<HeroBase, Long> {

    Optional<HeroBase> findByName(String name);

    List<HeroBase> findByNameIn(List<String> names);
}
