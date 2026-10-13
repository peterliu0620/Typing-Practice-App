package com.typing.content.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 英文词汇（四六级 / 考研）
 */
@Data
@Entity
@Table(name = "t_word_item")
public class WordItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 词书：cet6 六级 / kaoyan 考研 */
    @Column(nullable = false, length = 16)
    private String book;

    /** 单元号（按加载顺序每 N 个词一个单元） */
    @Column(nullable = false)
    private int unit;

    /** 英文单词 */
    @Column(nullable = false, length = 64)
    private String word;

    /** 音标 */
    @Column(length = 64)
    private String phonetic;

    /** 释义（中文） */
    @Column(nullable = false, length = 256)
    private String translation;

    /** 例句 */
    @Column(length = 512)
    private String example;

    /** 词根词缀 / 记忆提示（如 "quer(词根:询问) + ion(名:……的行为)"） */
    @Column(length = 128)
    private String root;

    /** 词频（来自考研真题语料统计，越大越常考） */
    @Column(name = "freq")
    private Integer freq;

    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
    }
}
