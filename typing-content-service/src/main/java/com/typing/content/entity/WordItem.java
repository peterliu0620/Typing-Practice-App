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

    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
    }
}
