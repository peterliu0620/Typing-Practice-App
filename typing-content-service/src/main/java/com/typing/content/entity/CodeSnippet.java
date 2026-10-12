package com.typing.content.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 编程语言代码片段（Java / Python）
 */
@Data
@Entity
@Table(name = "t_code_snippet")
public class CodeSnippet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 语言：java / python */
    @Column(nullable = false, length = 16)
    private String lang;

    /** 标题，如「for 循环打印九九乘法表」 */
    @Column(nullable = false, length = 128)
    private String title;

    /** 分类：basic / oop / collection / exception / common */
    @Column(nullable = false, length = 32)
    private String category;

    /** 难度：1 入门 / 2 进阶 / 3 高级 */
    @Column(nullable = false)
    private int difficulty;

    /** 代码原文（练习内容） */
    @Column(nullable = false, columnDefinition = "CLOB")
    private String code;

    /** 学习要点说明 */
    @Column(length = 512)
    private String description;

    /** 关键知识点，| 分隔 */
    @Column(length = 512)
    private String keyPoints;

    /** 字符数（用于估算练习时长） */
    private int charCount;

    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
        this.charCount = this.code == null ? 0 : this.code.length();
    }
}
