package com.sgzmatch.models.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "screenshot_asset")
@Getter
@Setter
public class ScreenshotAsset extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false, length = 16)
    private String category;

    @Column(nullable = false, length = 512)
    private String storageUrl;

    @Column(nullable = false, length = 64)
    private String checksumSha256;

    @Column(nullable = false, length = 32)
    private String preprocessStatus;
}
