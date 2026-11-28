package com.typing.content.service;

import com.typing.content.entity.ChineseText;
import com.typing.content.entity.CodeSnippet;
import com.typing.content.entity.CommonChar;
import com.typing.content.entity.SymbolItem;
import com.typing.content.entity.WordItem;
import com.typing.content.repository.ChineseTextRepository;
import com.typing.content.repository.CodeSnippetRepository;
import com.typing.content.repository.CommonCharRepository;
import com.typing.content.repository.SymbolItemRepository;
import com.typing.content.repository.WordItemRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 内容查询业务：代码片段、符号专项与词库的检索、随机抽取
 */
@Service
public class ContentService {

    private final CodeSnippetRepository snippetRepository;
    private final WordItemRepository wordRepository;
    private final SymbolItemRepository symbolRepository;
    private final ChineseTextRepository chineseTextRepository;
    private final CommonCharRepository commonCharRepository;
    private final ClozeService clozeService;

    public ContentService(CodeSnippetRepository snippetRepository,
                          WordItemRepository wordRepository,
                          SymbolItemRepository symbolRepository,
                          ChineseTextRepository chineseTextRepository,
                          CommonCharRepository commonCharRepository,
                          ClozeService clozeService) {
        this.snippetRepository = snippetRepository;
        this.wordRepository = wordRepository;
        this.symbolRepository = symbolRepository;
        this.chineseTextRepository = chineseTextRepository;
        this.commonCharRepository = commonCharRepository;
        this.clozeService = clozeService;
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

    /* ==================== 符号 / 代码模式专项 ==================== */

    public Page<SymbolItem> listSymbols(String lang, String category, int difficulty,
                                        int page, int size) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 200));
        return symbolRepository.search(lang, category, difficulty, pageable);
    }

    public List<SymbolItem> randomSymbols(String lang, String category, int difficulty, int count) {
        int n = Math.min(Math.max(count, 1), 30);
        return symbolRepository.random(lang, category, difficulty, PageRequest.of(0, n));
    }

    /** 符号专项元信息：分类与数量 */
    public Map<String, Object> symbolMeta() {
        return Map.of(
                "java", Map.of(
                        "name", "Java",
                        "categories", symbolRepository.findCategoriesByLang("java"),
                        "count", symbolRepository.countByLang("java")),
                "python", Map.of(
                        "name", "Python",
                        "categories", symbolRepository.findCategoriesByLang("python"),
                        "count", symbolRepository.countByLang("python")));
    }

    /* ==================== 中文练习文本 ==================== */

    public Page<ChineseText> listChineseTexts(String category, int difficulty,
                                              String keyword, int page, int size) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100));
        return chineseTextRepository.search(category, difficulty, keyword, pageable);
    }

    public ChineseText getChineseText(Long id) {
        return chineseTextRepository.findById(id)
                .orElseThrow(() -> new com.typing.common.BizException(404, "中文练习文本不存在"));
    }

    /** 随机抽取一篇用于练习 */
    public ChineseText randomChineseText(String category) {
        List<ChineseText> list = chineseTextRepository.randomByCategory(category, PageRequest.of(0, 1));
        if (list.isEmpty()) {
            throw new com.typing.common.BizException(404, "该分类题库为空");
        }
        return list.get(0);
    }

    /** 中文题库元信息：分类、难度、数量 */
    public Map<String, Object> chineseMeta() {
        return Map.of(
                "poetry", Map.of(
                        "name", "古诗词",
                        "difficulties", chineseTextRepository.findDifficultiesByCategory("poetry"),
                        "count", chineseTextRepository.countByCategory("poetry")),
                "quote", Map.of(
                        "name", "名言警句",
                        "difficulties", chineseTextRepository.findDifficultiesByCategory("quote"),
                        "count", chineseTextRepository.countByCategory("quote")),
                "classic", Map.of(
                        "name", "经典古文",
                        "difficulties", chineseTextRepository.findDifficultiesByCategory("classic"),
                        "count", chineseTextRepository.countByCategory("classic")),
                "prose", Map.of(
                        "name", "散文名篇",
                        "difficulties", chineseTextRepository.findDifficultiesByCategory("prose"),
                        "count", chineseTextRepository.countByCategory("prose")));
    }

    /* ==================== 常用汉字 ==================== */

    public Page<CommonChar> listCommonChars(int unit, int difficulty, String keyword, int page, int size) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 200));
        return commonCharRepository.search(unit, difficulty, keyword, pageable);
    }

    /** 随机抽取 N 个字组成一轮练习（默认 25 字，即一个单元的量） */
    public List<CommonChar> randomCommonChars(int unit, int difficulty, int count) {
        int n = Math.min(Math.max(count, 1), 50);
        return commonCharRepository.random(unit, difficulty, PageRequest.of(0, n));
    }

    /** 常用字库元信息：单元列表、难度、各单元数量 */
    public Map<String, Object> commonCharMeta() {
        List<Integer> units = commonCharRepository.findUnits();
        Map<String, Object> unitInfo = new java.util.LinkedHashMap<>();
        for (Integer u : units) {
            unitInfo.put("unit" + u, Map.of(
                    "name", "Unit " + u,
                    "difficulty", u <= 5 ? 1 : (u <= 10 ? 2 : 3),
                    "count", commonCharRepository.countByUnit(u)));
        }
        return Map.of(
                "name", "常用汉字",
                "units", units,
                "difficulties", commonCharRepository.findDifficulties(),
                "unitInfo", unitInfo,
                "count", commonCharRepository.count());
    }

    /* ==================== 代码补全（挖空） ==================== */

    /**
     * 把代码片段解析为「可见骨架 + 待输入空位」的片段序列。
     *
     * @param ratio 目标挖空比例（0.2 ~ 0.8），默认 0.6
     */
    public Map<String, Object> snippetCloze(Long id, double ratio) {
        CodeSnippet snippet = getSnippet(id);
        double r = ratio <= 0 ? 0.6 : Math.min(Math.max(ratio, 0.2), 0.8);
        List<ClozeService.Segment> segments = clozeService.analyze(snippet.getCode(), r);
        List<Map<String, String>> out = segments.stream()
                .map(s -> Map.of("type", s.type(), "text", s.text()))
                .toList();
        return Map.of(
                "snippetId", snippet.getId(),
                "lang", snippet.getLang(),
                "title", snippet.getTitle(),
                "segments", out);
    }
}
