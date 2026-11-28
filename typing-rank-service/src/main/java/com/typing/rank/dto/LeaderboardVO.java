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
    /** CPM（字/分）：中文文章与常用字模式的速度指标，其余类型为 0 */
    private Integer cpm;
    private double accuracy;
    private String type;
    private String subject;
    private String createdAt;
}
