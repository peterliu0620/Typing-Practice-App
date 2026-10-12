package com.typing.practice.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 错题本（练习中出错的单词 / 代码位置自动收集）
 */
@Data
@Entity
@Table(name = "t_mistake")
public class Mistake {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;

    /** 错题类型：code / word */
    @Column(length = 16)
    private String type;

    /** 内容引用 ID（单词 ID / 代码片段 ID） */
    private Long refId;

    /** 出错的单词或代码片段标题 */
    @Column(length = 128)
    private String title;

    /** 单词释义（word 类型） */
    @Column(length = 256)
    private String translation;

    /** 错误次数 */
    private int errorCount;

    /** 重练通过次数（2 次即标记掌握） */
    private int masteredCount;

    /** 是否已掌握 */
    private boolean mastered;

    private LocalDateTime lastErrorAt;
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
        this.lastErrorAt = LocalDateTime.now();
        if (this.errorCount == 0) {
            this.errorCount = 1;
        }
    }
}
