package com.typing.rank.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 成就徽章
 */
@Data
@Entity
@Table(name = "t_achievement",
        uniqueConstraints = @UniqueConstraint(columnNames = {"userId", "code"}))
public class Achievement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;

    /** 成就编码：first_practice / speed_60 / speed_80 / accuracy_100 / streak_3 / streak_7 / polyglot */
    @Column(length = 32)
    private String code;

    @Column(length = 64)
    private String name;

    @Column(length = 128)
    private String description;

    private LocalDateTime obtainedAt;

    @PrePersist
    public void prePersist() {
        this.obtainedAt = LocalDateTime.now();
    }
}
