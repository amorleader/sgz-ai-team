package com.sgzmatch.models.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "hero_record")
@Getter
@Setter
public class HeroRecord extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false, length = 64)
    private String heroName;

    @Column(length = 32)
    private String faction;

    private Integer redStarLevel;

    private Double confidenceScore;
}
