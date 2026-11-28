package com.typing.practice.service;

import com.typing.practice.dto.FinishSessionRequest;
import com.typing.practice.dto.StartSessionRequest;
import com.typing.practice.entity.Mistake;
import com.typing.practice.entity.PracticeRecord;
import com.typing.practice.entity.TypingSession;
import com.typing.practice.repository.MistakeRepository;
import com.typing.practice.repository.PracticeRecordRepository;
import com.typing.practice.repository.TypingSessionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 练习核心业务：会话、成绩、错题本、统计
 */
@Service
public class PracticeService {

    private static final Logger log = LoggerFactory.getLogger(PracticeService.class);

    private final TypingSessionRepository sessionRepository;
    private final PracticeRecordRepository recordRepository;
    private final MistakeRepository mistakeRepository;
    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${typing.rank-service-url:http://localhost:8084}")
    private String rankServiceUrl;

    public PracticeService(TypingSessionRepository sessionRepository,
                           PracticeRecordRepository recordRepository,
                           MistakeRepository mistakeRepository) {
        this.sessionRepository = sessionRepository;
        this.recordRepository = recordRepository;
        this.mistakeRepository = mistakeRepository;
    }

    /** 开始一个练习会话 */
    public Long startSession(Long userId, StartSessionRequest req) {
        if (!"code".equals(req.getType()) && !"word".equals(req.getType())
                && !"chinese".equals(req.getType()) && !"chinese_char".equals(req.getType())) {
            throw new com.typing.common.BizException("练习类型仅支持 code / word / chinese / chinese_char");
        }
        TypingSession session = new TypingSession();
        session.setUserId(userId);
        session.setType(req.getType());
        session.setRefId(req.getRefId());
        session.setSubject(req.getSubject());
        session.setTitle(req.getTitle());
        sessionRepository.save(session);
        return session.getId();
    }

    /** 提交成绩：计算指标、存记录、收错题、上报排行 */
    public com.typing.practice.dto.PracticeResultVO finishSession(Long userId, String username,
                                                                  Long sessionId, FinishSessionRequest req) {
        TypingSession session = sessionRepository.findByIdAndUserId(sessionId, userId)
                .orElseThrow(() -> new com.typing.common.BizException(404, "会话不存在或已结束"));
        if (!"ACTIVE".equals(session.getStatus())) {
            throw new com.typing.common.BizException("该会话已结束");
        }

        int errorChars = req.getErrors() == null ? 0 : req.getErrors().size();
        int totalChars = req.getTotalChars();
        double accuracy = totalChars == 0 ? 0
                : Math.max(0, 100.0 * (totalChars - errorChars) / totalChars);
        // WPM：每 5 个字符折算 1 个单词
        int wpm = (int) Math.round((totalChars / 5.0) / (req.getDurationSec() / 60.0));
        int cpm = (int) Math.round(totalChars / (req.getDurationSec() / 60.0));

        PracticeRecord record = new PracticeRecord();
        record.setUserId(userId);
        record.setType(session.getType());
        record.setRefId(session.getRefId());
        record.setTitle(session.getTitle());
        record.setSubject(session.getSubject());
        record.setWpm(wpm);
        record.setCpm(cpm);
        record.setAccuracy(accuracy);
        record.setDurationSec(req.getDurationSec());
        record.setTotalChars(totalChars);
        record.setErrorChars(errorChars);
        record.setGrade(gradeOf(session.getType(), wpm, cpm, accuracy));
        record.setErrorDetail(buildErrorDetail(req.getErrors()));
        recordRepository.save(record);

        session.setStatus("FINISHED");
        session.setFinishedAt(LocalDateTime.now());
        sessionRepository.save(session);

        boolean newBest = wpm > recordRepository.maxWpmByUser(userId);
        int newMistakes = collectMistakes(userId, session, req.getErrors());
        reportToRank(userId, username, record);

        return new com.typing.practice.dto.PracticeResultVO(
                com.typing.practice.dto.RecordVO.from(record), newBest, newMistakes,
                commentOf(session.getType(), wpm, cpm, accuracy));
    }

    /** 放弃会话 */
    public void abandonSession(Long userId, Long sessionId) {
        TypingSession session = sessionRepository.findByIdAndUserId(sessionId, userId)
                .orElseThrow(() -> new com.typing.common.BizException(404, "会话不存在"));
        session.setStatus("ABANDONED");
        session.setFinishedAt(LocalDateTime.now());
        sessionRepository.save(session);
    }

    /** 成绩历史（分页） */
    public Map<String, Object> listRecords(Long userId, String type, int page, int size) {
        var pageable = org.springframework.data.domain.PageRequest.of(
                Math.max(page, 0), Math.min(Math.max(size, 1), 100));
        var result = type == null || type.isBlank()
                ? recordRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable)
                : recordRepository.findByUserIdAndTypeOrderByCreatedAtDesc(userId, type, pageable);
        return Map.of("list", result.getContent().stream()
                        .map(com.typing.practice.dto.RecordVO::from).toList(),
                "total", result.getTotalElements());
    }

    /** 图表数据：最近 30 条 WPM 与正确率 */
    public Map<String, Object> chartData(Long userId, String type) {
        List<PracticeRecord> records = recordRepository.findHistoryForChart(userId, type == null ? "code" : type);
        int from = Math.max(0, records.size() - 30);
        List<PracticeRecord> recent = records.subList(from, records.size());
        return Map.of(
                "labels", recent.stream().map(r -> r.getCreatedAt().toLocalDate().toString()).toList(),
                "wpm", recent.stream().map(PracticeRecord::getWpm).toList(),
                "cpm", recent.stream().map(PracticeRecord::getCpm).toList(),
                "accuracy", recent.stream().map(r -> Math.round(r.getAccuracy() * 10) / 10.0).toList());
    }

    /** 错题本列表 */
    public Map<String, Object> listMistakes(Long userId, String type, int page, int size) {
        var pageable = org.springframework.data.domain.PageRequest.of(
                Math.max(page, 0), Math.min(Math.max(size, 1), 100));
        var result = type == null || type.isBlank()
                ? mistakeRepository.findByUserIdAndMasteredFalseOrderByLastErrorAtDesc(userId, pageable)
                : mistakeRepository.findByUserIdAndTypeAndMasteredFalseOrderByLastErrorAtDesc(userId, type, pageable);
        return Map.of("list", result.getContent().stream()
                        .map(com.typing.practice.dto.MistakeVO::from).toList(),
                "total", result.getTotalElements());
    }

    /** 重练通过一次：累计 2 次标记掌握 */
    public void markMistakePracticed(Long userId, Long mistakeId) {
        Mistake mistake = mistakeRepository.findById(mistakeId)
                .filter(m -> m.getUserId().equals(userId))
                .orElseThrow(() -> new com.typing.common.BizException(404, "错题不存在"));
        mistake.setMasteredCount(mistake.getMasteredCount() + 1);
        if (mistake.getMasteredCount() >= 2) {
            mistake.setMastered(true);
        }
        mistakeRepository.save(mistake);
    }

    /** 删除错题 */
    public void deleteMistake(Long userId, Long mistakeId) {
        Mistake mistake = mistakeRepository.findById(mistakeId)
                .filter(m -> m.getUserId().equals(userId))
                .orElseThrow(() -> new com.typing.common.BizException(404, "错题不存在"));
        mistakeRepository.delete(mistake);
    }

    /** 个人统计概览 */
    public com.typing.practice.dto.StatsVO stats(Long userId) {
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        return new com.typing.practice.dto.StatsVO(
                recordRepository.countByUser(userId),
                recordRepository.countByUserSince(userId, todayStart),
                Math.round(recordRepository.avgWpmByUser(userId) * 10) / 10.0,
                recordRepository.maxWpmByUser(userId),
                Math.round(recordRepository.avgAccuracyByUser(userId) * 10) / 10.0,
                recordRepository.totalDurationByUser(userId),
                mistakeRepository.countByUserIdAndMasteredFalse(userId));
    }

    // ---------------- 内部逻辑 ----------------

    /** 收集错题：word / chinese_char 按单字词，code / chinese 按内容聚合 */
    private int collectMistakes(Long userId, TypingSession session, List<FinishSessionRequest.ErrorItem> errors) {
        if (errors == null || errors.isEmpty()) {
            return 0;
        }
        int newCount = 0;
        if ("word".equals(session.getType()) || "chinese_char".equals(session.getType())) {
            for (FinishSessionRequest.ErrorItem e : errors) {
                if (e.getRefId() == null) {
                    continue;
                }
                Mistake exist = mistakeRepository
                        .findByUserIdAndTypeAndRefId(userId, session.getType(), e.getRefId()).orElse(null);
                if (exist == null) {
                    Mistake m = new Mistake();
                    m.setUserId(userId);
                    m.setType(session.getType());
                    m.setRefId(e.getRefId());
                    m.setTitle(e.getExpected());
                    m.setTranslation(e.getTranslation());
                    m.setErrorCount(1);
                    m.setMastered(false);
                    mistakeRepository.save(m);
                    newCount++;
                } else {
                    exist.setErrorCount(exist.getErrorCount() + 1);
                    exist.setLastErrorAt(LocalDateTime.now());
                    if (exist.isMastered()) {
                        exist.setMastered(false);
                        exist.setMasteredCount(0);
                    }
                    mistakeRepository.save(exist);
                }
            }
        } else {
            // code / chinese 模式：同一篇内容的错误聚合为一条错题
            Mistake exist = mistakeRepository
                    .findByUserIdAndTypeAndRefId(userId, session.getType(), session.getRefId()).orElse(null);
            if (exist == null) {
                Mistake m = new Mistake();
                m.setUserId(userId);
                m.setType(session.getType());
                m.setRefId(session.getRefId());
                m.setTitle(session.getTitle());
                m.setErrorCount(errors.size());
                m.setMastered(false);
                mistakeRepository.save(m);
                newCount = 1;
            } else {
                exist.setErrorCount(exist.getErrorCount() + errors.size());
                exist.setLastErrorAt(LocalDateTime.now());
                if (exist.isMastered()) {
                    exist.setMastered(false);
                    exist.setMasteredCount(0);
                }
                mistakeRepository.save(exist);
            }
        }
        return newCount;
    }

    /** 上报成绩到排行服务（失败不影响主流程） */
    private void reportToRank(Long userId, String username, PracticeRecord record) {
        try {
            Map<String, Object> body = new HashMap<>();
            body.put("userId", userId);
            body.put("username", username);
            body.put("type", record.getType());
            body.put("subject", record.getSubject());
            body.put("wpm", record.getWpm());
            body.put("cpm", record.getCpm());
            body.put("accuracy", record.getAccuracy());
            body.put("recordId", record.getId());
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            restTemplate.postForEntity(rankServiceUrl + "/api/rank/report",
                    new HttpEntity<>(body, headers), Map.class);
        } catch (Exception e) {
            log.warn("上报排行服务失败（不影响练习）: {}", e.getMessage());
        }
    }

    private String buildErrorDetail(List<FinishSessionRequest.ErrorItem> errors) {
        if (errors == null || errors.isEmpty()) {
            return "[]";
        }
        try {
            return new com.fasterxml.jackson.databind.ObjectMapper().writeValueAsString(errors);
        } catch (Exception e) {
            return "[]";
        }
    }

    /**
     * 等级评定：S 极速且高准确 / A 优秀 / B 良好 / C 及格 / D 待提高。
     * 代码与词汇按 WPM（每 5 字符折算 1 词）；
     * 中文（文章 chinese / 常用字 chinese_char）按 CPM（字/分钟）——汉字一字一意，
     * WPM 折算不适用，且正常中文打字速度远低于同数值的英文 WPM，故单列标准
     * （参考：普通用户 40~60 字/分）。
     */
    private String gradeOf(String type, int wpm, int cpm, double accuracy) {
        if (accuracy < 80) {
            return "D";
        }
        if ("chinese".equals(type) || "chinese_char".equals(type)) {
            if (cpm >= 100 && accuracy >= 98) {
                return "S";
            }
            if (cpm >= 70 && accuracy >= 95) {
                return "A";
            }
            if (cpm >= 45 && accuracy >= 90) {
                return "B";
            }
            return "C";
        }
        if (wpm >= 80 && accuracy >= 98) {
            return "S";
        }
        if (wpm >= 60 && accuracy >= 95) {
            return "A";
        }
        if (wpm >= 40 && accuracy >= 90) {
            return "B";
        }
        return "C";
    }

    private String commentOf(String type, int wpm, int cpm, double accuracy) {
        if (accuracy < 80) {
            return "正确率偏低，先求稳再提速，建议把出错的内容加入重练。";
        }
        boolean chineseSpeed = "chinese".equals(type) || "chinese_char".equals(type);
        int speed = chineseSpeed ? cpm : wpm;
        int fast = chineseSpeed ? 100 : 80;
        int good = chineseSpeed ? 70 : 60;
        int ok = chineseSpeed ? 45 : 40;
        if (speed >= fast) {
            return "行云流水！这个速度已经超过大多数使用者了。";
        }
        if (speed >= good) {
            return "相当不错！保持节奏，注意常见易错字符。";
        }
        if (speed >= ok) {
            return "稳定进步中，盲打熟练后速度还会上一个台阶。";
        }
        return "起步顺利，多练几遍肌肉记忆就形成了。";
    }
}
