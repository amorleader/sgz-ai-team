package com.sgzmatch.models.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "game_script")
@Getter
@Setter
public class GameScript extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 64)
    private String scriptCode;

    @Column(nullable = false, length = 128)
    private String scriptName;

    @Column(nullable = false, length = 32)
    private String status = "ACTIVE";

    @Column(columnDefinition = "TEXT")
    private String strengthNotes;
}
