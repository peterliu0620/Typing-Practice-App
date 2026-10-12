package com.typing.rank.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 每日打卡
 */
@Data
@Entity
@Table(name = "t_checkin",
        uniqueConstraints = @UniqueConstraint(columnNames = {"userId", "checkinDate"}))
public class Checkin {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;

    private LocalDate checkinDate;

    /** 截至本次打卡的连续天数 */
    private int streakDays;

    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
    }
}
