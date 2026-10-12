package com.typing.content.controller;

import com.typing.common.Result;
import com.typing.content.entity.CodeSnippet;
import com.typing.content.entity.WordItem;
import com.typing.content.service.ContentService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 内容查询接口。内容为公共资源，网关放行（无需登录）。
 */
@RestController
@RequestMapping("/api/content")
public class ContentController {

    private final ContentService contentService;

    public ContentController(ContentService contentService) {
        this.contentService = contentService;
    }

    /** 题库元信息：语言、分类、难度、数量 */
    @GetMapping("/snippets/meta")
    public Result<Map<String, Object>> snippetMeta() {
        return Result.ok(contentService.snippetMeta());
    }

    /** 代码片段列表 */
    @GetMapping("/snippets")
    public Result<Map<String, Object>> listSnippets(
            @RequestParam String lang,
            @RequestParam(required = false) String category,
            @RequestParam(defaultValue = "0") int difficulty,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        var result = contentService.listSnippets(lang, category, difficulty, keyword, page, size);
        return Result.ok(Map.of(
                "list", result.getContent(),
                "total", result.getTotalElements()));
    }

    @GetMapping("/snippets/random")
    public Result<CodeSnippet> randomSnippet(@RequestParam String lang) {
        return Result.ok(contentService.randomSnippet(lang));
    }

    @GetMapping("/snippets/{id}")
    public Result<CodeSnippet> getSnippet(@PathVariable Long id) {
        return Result.ok(contentService.getSnippet(id));
    }

    /** 词库元信息：词书、单元、数量 */
    @GetMapping("/words/meta")
    public Result<Map<String, Object>> wordMeta() {
        return Result.ok(contentService.wordMeta());
    }

    /** 词汇列表 */
    @GetMapping("/words")
    public Result<Map<String, Object>> listWords(
            @RequestParam String book,
            @RequestParam(defaultValue = "0") int unit,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        var result = contentService.listWords(book, unit, keyword, page, size);
        return Result.ok(Map.of(
                "list", result.getContent(),
                "total", result.getTotalElements()));
    }

    /** 随机抽取 N 个词 */
    @GetMapping("/words/random")
    public Result<List<WordItem>> randomWords(
            @RequestParam String book,
            @RequestParam(defaultValue = "10") int count) {
        return Result.ok(contentService.randomWords(book, count));
    }
}
