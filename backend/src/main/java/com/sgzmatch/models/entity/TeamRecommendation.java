package com.sgzmatch.models.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "team_recommendation")
@Getter
@Setter
public class TeamRecommendation extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false)
    private Long scriptId;

    @Column(nullable = false, length = 16)
    private String scenarioType;

    @Column(nullable = false, length = 32)
    private String recommendationStatus;

    @Column(nullable = false, length = 64)
    private String modelName = "gpt-4o-mini";

    @Column(columnDefinition = "TEXT")
    private String summaryText;
}
