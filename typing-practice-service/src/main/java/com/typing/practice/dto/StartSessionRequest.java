package com.typing.practice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * 开始练习会话请求
 */
@Data
public class StartSessionRequest {

    /** code / word */
    @NotBlank(message = "练习类型不能为空")
    private String type;

    /** 内容 ID：代码片段 ID 或单词 ID */
    @NotNull(message = "内容 ID 不能为空")
    private Long refId;

    /** 内容标题快照 */
    private String title;

    /** 语言或词书：java / python / cet6 / kaoyan */
    private String subject;
}
