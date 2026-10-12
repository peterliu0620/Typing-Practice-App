package com.typing.practice.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 打字会话（一次练习的生命周期）
 */
@Data
@Entity
@Table(name = "t_typing_session")
public class TypingSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;

    /** 会话类型：code 代码练习 / word 词汇练习 */
    @Column(length = 16)
    private String type;

    /** 内容引用 ID（代码片段 ID 或单词 ID） */
    private Long refId;

    /** 语言或词书（java / python / cet6 / kaoyan） */
    @Column(length = 16)
    private String subject;

    /** 内容快照标题（如「for 循环」或单词本身） */
    @Column(length = 128)
    private String title;

    /** 状态：ACTIVE / FINISHED / ABANDONED */
    @Column(length = 16)
    private String status;

    private LocalDateTime startedAt;
    private LocalDateTime finishedAt;

    @PrePersist
    public void prePersist() {
        this.startedAt = LocalDateTime.now();
        if (this.status == null) {
            this.status = "ACTIVE";
        }
    }
}
