package com.typing.content.service;

import com.typing.content.entity.CodeSnippet;
import com.typing.content.entity.WordItem;
import com.typing.content.repository.CodeSnippetRepository;
import com.typing.content.repository.WordItemRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 内容查询业务：代码片段与词库的检索、随机抽取
 */
@Service
public class ContentService {

    private final CodeSnippetRepository snippetRepository;
    private final WordItemRepository wordRepository;

    public ContentService(CodeSnippetRepository snippetRepository,
                          WordItemRepository wordRepository) {
        this.snippetRepository = snippetRepository;
        this.wordRepository = wordRepository;
    }

    public Page<CodeSnippet> listSnippets(String lang, String category, int difficulty,
                                          String keyword, int page, int size) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100));
        return snippetRepository.search(lang, category, difficulty, keyword, pageable);
    }

    public CodeSnippet getSnippet(Long id) {
        return snippetRepository.findById(id)
                .orElseThrow(() -> new com.typing.common.BizException(404, "代码片段不存在"));
    }

    /** 随机抽取一条用于练习 */
    public CodeSnippet randomSnippet(String lang) {
        List<CodeSnippet> list = snippetRepository.randomByLang(lang, PageRequest.of(0, 1));
        if (list.isEmpty()) {
            throw new com.typing.common.BizException(404, "该语言题库为空");
        }
        return list.get(0);
    }

    public Map<String, Object> snippetMeta() {
        return Map.of(
                "java", Map.of(
                        "name", "Java",
                        "categories", snippetRepository.findCategoriesByLang("java"),
                        "difficulties", snippetRepository.findDifficultiesByLang("java"),
                        "count", snippetRepository.countByLang("java")),
                "python", Map.of(
                        "name", "Python",
                        "categories", snippetRepository.findCategoriesByLang("python"),
                        "difficulties", snippetRepository.findDifficultiesByLang("python"),
                        "count", snippetRepository.countByLang("python")));
    }

    public Page<WordItem> listWords(String book, int unit, String keyword, int page, int size) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 200));
        return wordRepository.search(book, unit, keyword, pageable);
    }

    /** 随机抽取 N 个词组成一轮练习 */
    public List<WordItem> randomWords(String book, int count) {
        int n = Math.min(Math.max(count, 1), 50);
        return wordRepository.randomByBook(book, PageRequest.of(0, n));
    }

    public Map<String, Object> wordMeta() {
        return Map.of(
                "cet6", Map.of(
                        "name", "英语六级词汇",
                        "units", wordRepository.findUnitsByBook("cet6"),
                        "count", wordRepository.countByBook("cet6")),
                "kaoyan", Map.of(
                        "name", "考研词汇",
                        "units", wordRepository.findUnitsByBook("kaoyan"),
                        "count", wordRepository.countByBook("kaoyan")));
    }
}
