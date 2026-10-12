package com.typing.practice.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 成绩记录（每次完成练习一条）
 */
@Data
@Entity
@Table(name = "t_practice_record")
public class PracticeRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;

    /** 练习类型：code / word */
    @Column(length = 16)
    private String type;

    /** 内容引用 ID */
    private Long refId;

    /** 内容标题快照 */
    @Column(length = 128)
    private String title;

    /** 语言或词书（java / python / cet6 / kaoyan） */
    @Column(length = 16)
    private String subject;

    /** 每分钟单词数 */
    private int wpm;

    /** 每分钟字符数 */
    private int cpm;

    /** 正确率 0-100 */
    private double accuracy;

    /** 用时（秒） */
    private int durationSec;

    /** 总字符数 */
    private int totalChars;

    /** 错误字符数 */
    private int errorChars;

    /** 等级：S / A / B / C / D */
    @Column(length = 4)
    private String grade;

    /** 错误明细 JSON：[{expected, actual, position}] */
    @Column(columnDefinition = "CLOB")
    private String errorDetail;

    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
    }
}
