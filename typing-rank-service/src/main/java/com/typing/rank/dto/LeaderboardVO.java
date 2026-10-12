package com.typing.rank.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 排行榜条目
 */
@Data
@AllArgsConstructor
public class LeaderboardVO {

    private int rank;
    private Long userId;
    private String username;
    private int wpm;
    private double accuracy;
    private String type;
    private String subject;
    private String createdAt;
}
