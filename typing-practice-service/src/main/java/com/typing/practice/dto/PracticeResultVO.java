package com.typing.practice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

/**
 * 完成练习的返回：成绩 + 提示
 */
@Data
@AllArgsConstructor
public class PracticeResultVO {

    private RecordVO record;
    /** 是否刷新个人最高速 */
    private boolean newBestWpm;
    /** 新收集的错题数 */
    private int newMistakes;
    /** 评语 */
    private String comment;
}
