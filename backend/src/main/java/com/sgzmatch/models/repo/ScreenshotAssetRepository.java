package com.sgzmatch.models.repo;

import com.sgzmatch.models.entity.ScreenshotAsset;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ScreenshotAssetRepository extends JpaRepository<ScreenshotAsset, Long> {
    List<ScreenshotAsset> findByUserId(Long userId);
}
