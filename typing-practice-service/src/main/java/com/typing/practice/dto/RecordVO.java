package com.typing.practice.dto;

import com.typing.practice.entity.PracticeRecord;
import lombok.Data;

/**
 * 成绩记录视图对象
 */
@Data
public class RecordVO {

    private Long id;
    private String type;
    private Long refId;
    private String title;
    private String subject;
    private int wpm;
    private int cpm;
    private double accuracy;
    private int durationSec;
    private int totalChars;
    private int errorChars;
    private String grade;
    private String createdAt;

    public static RecordVO from(PracticeRecord r) {
        RecordVO vo = new RecordVO();
        vo.setId(r.getId());
        vo.setType(r.getType());
        vo.setRefId(r.getRefId());
        vo.setTitle(r.getTitle());
        vo.setSubject(r.getSubject());
        vo.setWpm(r.getWpm());
        vo.setCpm(r.getCpm());
        vo.setAccuracy(Math.round(r.getAccuracy() * 10) / 10.0);
        vo.setDurationSec(r.getDurationSec());
        vo.setTotalChars(r.getTotalChars());
        vo.setErrorChars(r.getErrorChars());
        vo.setGrade(r.getGrade());
        vo.setCreatedAt(r.getCreatedAt().toString());
        return vo;
    }
}
