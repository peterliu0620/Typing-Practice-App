package com.typing.content.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 中文练习文本（古诗词 / 名言警句 / 经典古文 / 散文名篇，均为公有领域内容）
 */
@Data
@Entity
@Table(name = "t_chinese_text")
public class ChineseText {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 分类：poetry 古诗词 / quote 名言警句 / classic 经典古文 / prose 散文名篇 */
    @Column(nullable = false, length = 16)
    private String category;

    /** 标题，如「静夜思」「陋室铭」 */
    @Column(nullable = false, length = 128)
    private String title;

    /** 作者或出处，如「李白」「《论语》」 */
    @Column(length = 64)
    private String author;

    /** 难度：1 入门 / 2 进阶 / 3 高级 */
    @Column(nullable = false)
    private int difficulty;

    /** 正文（含中文标点，逐字输入） */
    @Column(nullable = false, columnDefinition = "CLOB")
    private String content;

    /** 一句导读（练习前暖场） */
    @Column(length = 256)
    private String comment;

    /** 字符数（用于估算练习时长） */
    private int charCount;

    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
        this.charCount = this.content == null ? 0 : this.content.length();
    }
}
