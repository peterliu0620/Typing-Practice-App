package com.typing.practice.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * 提交练习成绩请求
 */
@Data
public class FinishSessionRequest {

    /** 用时（秒） */
    @NotNull(message = "用时不能为空")
    @Min(value = 1, message = "用时至少 1 秒")
    private Integer durationSec;

    /** 总字符数（含空格与标点） */
    @NotNull(message = "总字符数不能为空")
    @Min(value = 1, message = "总字符数至少 1")
    private Integer totalChars;

    /** 错误明细 */
    private List<ErrorItem> errors;

    /**
     * 单条错误：expected 正确内容（单词模式下为整个单词），actual 实际输入
     */
    @Data
    public static class ErrorItem {
        private String expected;
        private String actual;
        /** 单词模式：出错的单词 ID */
        private Long refId;
        /** 单词模式：单词释义（用于错题本展示） */
        private String translation;
    }
}
