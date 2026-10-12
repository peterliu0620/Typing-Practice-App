package com.typing.practice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 个人统计概览
 */
@Data
@AllArgsConstructor
public class StatsVO {

    /** 累计练习次数 */
    private long totalPractices;
    /** 今日练习次数 */
    private long todayPractices;
    /** 平均 WPM */
    private double avgWpm;
    /** 最高 WPM */
    private int bestWpm;
    /** 平均正确率 */
    private double avgAccuracy;
    /** 累计练习时长（秒） */
    private long totalDurationSec;
    /** 未掌握错题数 */
    private long openMistakes;
}
