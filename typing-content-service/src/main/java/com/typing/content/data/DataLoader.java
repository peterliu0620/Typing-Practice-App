package com.typing.content.data;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.typing.content.entity.CodeSnippet;
import com.typing.content.entity.SymbolItem;
import com.typing.content.entity.WordItem;
import com.typing.content.repository.CodeSnippetRepository;
import com.typing.content.repository.SymbolItemRepository;
import com.typing.content.repository.WordItemRepository;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.util.List;
import java.util.Map;

/**
 * 题库数据加载器：服务首次启动且库为空时，从 classpath:data/*.json 导入初始题库。
 * 数据文件：
 *   java-snippets.json / python-snippets.json —— 代码片段
 *   symbols.json                             —— 编程符号 / 代码模式专项
 *   cet6.json / kaoyan.json                  —— 词汇
 */
@Component
public class DataLoader {

    private static final Logger log = LoggerFactory.getLogger(DataLoader.class);

    private final CodeSnippetRepository snippetRepository;
    private final WordItemRepository wordRepository;
    private final SymbolItemRepository symbolRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${typing.content.seed-on-start:true}")
    private boolean seedOnStart;

    @Value("${typing.content.words-per-unit:25}")
    private int wordsPerUnit;

    public DataLoader(CodeSnippetRepository snippetRepository,
                      WordItemRepository wordRepository,
                      SymbolItemRepository symbolRepository) {
        this.snippetRepository = snippetRepository;
        this.wordRepository = wordRepository;
        this.symbolRepository = symbolRepository;
    }

    @PostConstruct
    public void load() {
        if (!seedOnStart) {
            return;
        }
        seedSnippets();
        seedWords();
        seedSymbols();
    }

    private void seedSymbols() {
        if (symbolRepository.count() > 0) {
            log.info("符号专项题库已存在（{} 条），跳过导入", symbolRepository.count());
            return;
        }
        try (InputStream in = new ClassPathResource("data/symbols.json").getInputStream()) {
            List<Map<String, Object>> items = objectMapper.readValue(
                    in, objectMapper.getTypeFactory().constructCollectionType(List.class, Map.class));
            for (Map<String, Object> item : items) {
                SymbolItem s = new SymbolItem();
                s.setLang((String) item.getOrDefault("lang", "java"));
                s.setCategory((String) item.getOrDefault("category", "bracket"));
                s.setDifficulty(((Number) item.getOrDefault("difficulty", 1)).intValue());
                s.setText((String) item.get("text"));
                s.setHint((String) item.getOrDefault("hint", ""));
                symbolRepository.save(s);
            }
            log.info("导入 symbols.json：{} 条", items.size());
        } catch (Exception e) {
            log.warn("导入 symbols.json 失败: {}", e.getMessage());
        }
    }

    private void seedSnippets() {
        if (snippetRepository.count() > 0) {
            log.info("代码片段题库已存在（{} 条），跳过导入", snippetRepository.count());
            return;
        }
        int total = 0;
        total += importSnippetFile("java-snippets.json", "java");
        total += importSnippetFile("python-snippets.json", "python");
        log.info("代码片段题库导入完成：{} 条", total);
    }

    private int importSnippetFile(String fileName, String lang) {
        try (InputStream in = new ClassPathResource("data/" + fileName).getInputStream()) {
            List<Map<String, Object>> items = objectMapper.readValue(
                    in, objectMapper.getTypeFactory().constructCollectionType(List.class, Map.class));
            for (Map<String, Object> item : items) {
                CodeSnippet s = new CodeSnippet();
                s.setLang(lang);
                s.setTitle((String) item.get("title"));
                s.setCategory((String) item.getOrDefault("category", "basic"));
                s.setDifficulty(((Number) item.getOrDefault("difficulty", 1)).intValue());
                s.setCode((String) item.get("code"));
                s.setDescription((String) item.getOrDefault("description", ""));
                s.setKeyPoints((String) item.getOrDefault("keyPoints", ""));
                snippetRepository.save(s);
            }
            log.info("导入 {}：{} 条", fileName, items.size());
            return items.size();
        } catch (Exception e) {
            log.warn("导入 {} 失败（可稍后通过接口补充数据）: {}", fileName, e.getMessage());
            return 0;
        }
    }

    private void seedWords() {
        if (wordRepository.count() > 0) {
            log.info("词库已存在（{} 词），跳过导入", wordRepository.count());
            return;
        }
        int total = 0;
        total += importWordFile("cet6.json", "cet6");
        total += importWordFile("kaoyan.json", "kaoyan");
        log.info("词库导入完成：{} 词", total);
    }

    private int importWordFile(String fileName, String book) {
        try (InputStream in = new ClassPathResource("data/" + fileName).getInputStream()) {
            List<Map<String, Object>> items = objectMapper.readValue(
                    in, objectMapper.getTypeFactory().constructCollectionType(List.class, Map.class));
            int unit = 1;
            int countInUnit = 0;
            for (Map<String, Object> item : items) {
                if (countInUnit >= wordsPerUnit) {
                    unit++;
                    countInUnit = 0;
                }
                WordItem w = new WordItem();
                w.setBook(book);
                w.setUnit(unit);
                w.setWord((String) item.get("word"));
                w.setPhonetic((String) item.getOrDefault("phonetic", ""));
                w.setTranslation((String) item.getOrDefault("translation", ""));
                w.setExample((String) item.getOrDefault("example", ""));
                w.setRoot((String) item.getOrDefault("root", ""));
                Object freq = item.get("freq");
                w.setFreq(freq instanceof Number ? ((Number) freq).intValue() : null);
                wordRepository.save(w);
                countInUnit++;
            }
            log.info("导入 {}：{} 词（{} 个单元）", fileName, items.size(), unit);
            return items.size();
        } catch (Exception e) {
            log.warn("导入 {} 失败（可稍后通过接口补充数据）: {}", fileName, e.getMessage());
            return 0;
        }
    }
}
