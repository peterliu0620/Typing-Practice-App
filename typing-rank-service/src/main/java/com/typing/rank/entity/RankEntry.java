package com.typing.rank.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 排行成绩条目（练习服务上报的快照）
 */
@Data
@Entity
@Table(name = "t_rank_entry")
public class RankEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;

    @Column(length = 32)
    private String username;

    /** code / word */
    @Column(length = 16)
    private String type;

    /** java / python / cet6 / kaoyan */
    @Column(length = 16)
    private String subject;

    private int wpm;

    private double accuracy;

    /** 来源成绩记录 ID */
    private Long recordId;

    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
    }
}
