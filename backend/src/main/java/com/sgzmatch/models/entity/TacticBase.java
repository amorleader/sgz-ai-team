package com.sgzmatch.models.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "tactic_base")
@Getter
@Setter
public class TacticBase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 64)
    private String tacticName;

    @Column(nullable = false, length = 16)
    private String tacticType;

    @Column(length = 64)
    private String effectType;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(length = 64)
    private String armsLimit;
}
