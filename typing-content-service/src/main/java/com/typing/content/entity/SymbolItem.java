package com.typing.content.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 编程符号 / 代码模式专项练习条目。
 *
 * 与整段代码练习不同，这里聚焦编程打字的高频痛点位：
 * 括号配对、组合运算符、标点、关键字与常见代码结构骨架。
 */
@Data
@Entity
@Table(name = "t_symbol_item")
public class SymbolItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 语言：java / python */
    @Column(nullable = false, length = 16)
    private String lang;

    /** 分类：bracket 括号 / operator 运算符 / punct 标点 / keyword 关键字 / structure 代码结构 */
    @Column(nullable = false, length = 32)
    private String category;

    /** 难度：1 入门 / 2 进阶 / 3 高级 */
    @Column(nullable = false)
    private int difficulty;

    /** 练习内容（符号序列或代码片段） */
    @Column(nullable = false, length = 512)
    private String text;

    /** 指法 / 记忆提示 */
    @Column(length = 128)
    private String hint;

    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
    }
}
