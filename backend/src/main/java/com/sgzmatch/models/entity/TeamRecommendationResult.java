package com.sgzmatch.models.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "team_recommendation_result")
@Getter
@Setter
public class TeamRecommendationResult extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long recommendationId;

    @Column(nullable = false)
    private Integer rankNo;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String lineupPayload;

    private Double powerScore;

    @Column(columnDefinition = "TEXT")
    private String counterAnalysis;

    @Column(columnDefinition = "TEXT")
    private String tacticExplanation;
}
