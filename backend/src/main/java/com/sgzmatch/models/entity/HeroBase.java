package com.sgzmatch.models.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.Map;

@Entity
@Table(name = "hero_base")
@Getter
@Setter
public class HeroBase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 64)
    private String name;

    @Column(length = 16)
    private String camp;

    private Short star;

    @Column(length = 128)
    private String armsType;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private Map<String, String> armsAdapt;

    @Column(length = 64)
    private String uniqueTactic;

    @Column(length = 16)
    private String uniqueTacticType;

    @Column(columnDefinition = "TEXT")
    private String uniqueTacticDesc;

    @Column(length = 128)
    private String fateGroup;

    @Column(columnDefinition = "TEXT")
    private String fateMembers;

    @Column(columnDefinition = "TEXT")
    private String fateBonus;

    @Column(length = 64)
    private String position;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private Map<String, Object> baseAttr;

    @Column(length = 255)
    private String remark;
}
