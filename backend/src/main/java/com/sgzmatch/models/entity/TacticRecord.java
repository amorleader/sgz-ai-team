package com.sgzmatch.models.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "tactic_record")
@Getter
@Setter
public class TacticRecord extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false, length = 128)
    private String tacticName;

    @Column(length = 32)
    private String tacticType;

    private Double confidenceScore;
}
