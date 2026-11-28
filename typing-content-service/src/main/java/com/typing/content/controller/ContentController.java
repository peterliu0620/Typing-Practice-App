package com.typing.content.controller;

import com.typing.common.Result;
import com.typing.content.entity.ChineseText;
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

    /** 代码补全：把片段解析为「可见骨架 + 待输入空位」 */
    @GetMapping("/snippets/{id}/cloze")
    public Result<Map<String, Object>> snippetCloze(
            @PathVariable Long id,
            @RequestParam(defaultValue = "0.6") double ratio) {
        return Result.ok(contentService.snippetCloze(id, ratio));
    }

    /* ==================== 符号 / 代码模式专项 ==================== */

    /** 符号专项元信息 */
    @GetMapping("/symbols/meta")
    public Result<Map<String, Object>> symbolMeta() {
        return Result.ok(contentService.symbolMeta());
    }

    /** 符号专项列表 */
    @GetMapping("/symbols")
    public Result<Map<String, Object>> listSymbols(
            @RequestParam String lang,
            @RequestParam(required = false) String category,
            @RequestParam(defaultValue = "0") int difficulty,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        var result = contentService.listSymbols(lang, category, difficulty, page, size);
        return Result.ok(Map.of(
                "list", result.getContent(),
                "total", result.getTotalElements()));
    }

    /** 随机抽取 N 条符号专项（用于连续训练） */
    @GetMapping("/symbols/random")
    public Result<List<com.typing.content.entity.SymbolItem>> randomSymbols(
            @RequestParam String lang,
            @RequestParam(required = false) String category,
            @RequestParam(defaultValue = "0") int difficulty,
            @RequestParam(defaultValue = "10") int count) {
        return Result.ok(contentService.randomSymbols(lang, category, difficulty, count));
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

    /* ==================== 中文练习文本 ==================== */

    /** 中文题库元信息：分类、难度、数量 */
    @GetMapping("/chinese/meta")
    public Result<Map<String, Object>> chineseMeta() {
        return Result.ok(contentService.chineseMeta());
    }

    /** 中文文本列表 */
    @GetMapping("/chinese")
    public Result<Map<String, Object>> listChineseTexts(
            @RequestParam String category,
            @RequestParam(defaultValue = "0") int difficulty,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        var result = contentService.listChineseTexts(category, difficulty, keyword, page, size);
        return Result.ok(Map.of(
                "list", result.getContent(),
                "total", result.getTotalElements()));
    }

    /** 中文文本详情 */
    @GetMapping("/chinese/{id}")
    public Result<ChineseText> getChineseText(@PathVariable Long id) {
        return Result.ok(contentService.getChineseText(id));
    }

    /** 随机抽取一篇中文文本 */
    @GetMapping("/chinese/random")
    public Result<ChineseText> randomChineseText(@RequestParam String category) {
        return Result.ok(contentService.randomChineseText(category));
    }

    /* ==================== 常用汉字 ==================== */

    /** 常用字库元信息：单元、难度、各单元数量 */
    @GetMapping("/chars/meta")
    public Result<Map<String, Object>> commonCharMeta() {
        return Result.ok(contentService.commonCharMeta());
    }

    /** 常用字列表（按字频排序） */
    @GetMapping("/chars")
    public Result<Map<String, Object>> listCommonChars(
            @RequestParam(defaultValue = "0") int unit,
            @RequestParam(defaultValue = "0") int difficulty,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        var result = contentService.listCommonChars(unit, difficulty, keyword, page, size);
        return Result.ok(Map.of(
                "list", result.getContent(),
                "total", result.getTotalElements()));
    }

    /** 随机抽取 N 个常用字 */
    @GetMapping("/chars/random")
    public Result<List<com.typing.content.entity.CommonChar>> randomCommonChars(
            @RequestParam(defaultValue = "0") int unit,
            @RequestParam(defaultValue = "0") int difficulty,
            @RequestParam(defaultValue = "25") int count) {
        return Result.ok(contentService.randomCommonChars(unit, difficulty, count));
    }
}
