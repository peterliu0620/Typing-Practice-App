package com.typing.content.entity;

import jakarta.persistence.*;
import lombok.Data;

/**
 * 常用汉字（最常用 350 字，出自《现代汉语常用字表》高频核心字）
 * 练习方式：看拼音 + 组词提示，输入对应汉字
 */
@Data
@Entity
@Table(name = "t_common_char")
public class CommonChar {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 汉字（单字） */
    @Column(nullable = false, length = 4)
    private String ch;

    /** 拼音（常用读音），如「de」 */
    @Column(nullable = false, length = 16)
    private String pinyin;

    /** 常用词，辅助记忆，如「目的」 */
    @Column(nullable = false, length = 32)
    private String word;

    /** 单元：1 ~ 14，每单元 25 字，按字频降序 */
    @Column(nullable = false)
    private int unit;

    /** 难度：1 入门（Unit 1-5）/ 2 进阶（Unit 6-10）/ 3 高级（Unit 11-14） */
    @Column(nullable = false)
    private int difficulty;

    /** 字频排序号（1 最常用） */
    @Column(nullable = false)
    private int sortNo;
}
