package com.typing.rank.service;

import com.typing.rank.dto.LeaderboardVO;
import com.typing.rank.entity.Achievement;
import com.typing.rank.entity.Checkin;
import com.typing.rank.entity.RankEntry;
import com.typing.rank.repository.AchievementRepository;
import com.typing.rank.repository.CheckinRepository;
import com.typing.rank.repository.RankEntryRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 排行业务：排行榜、打卡、成就
 */
@Service
public class RankService {

    private final RankEntryRepository entryRepository;
    private final CheckinRepository checkinRepository;
    private final AchievementRepository achievementRepository;

    public RankService(RankEntryRepository entryRepository,
                       CheckinRepository checkinRepository,
                       AchievementRepository achievementRepository) {
        this.entryRepository = entryRepository;
        this.checkinRepository = checkinRepository;
        this.achievementRepository = achievementRepository;
    }

    /** 接收练习服务上报的成绩，并检查成就 */
    public void report(Long userId, String username, String type, String subject,
                       int wpm, int cpm, double accuracy, Long recordId) {
        RankEntry entry = new RankEntry();
        entry.setUserId(userId);
        entry.setUsername(username != null ? username : "用户" + userId);
        entry.setType(type);
        entry.setSubject(subject);
        entry.setWpm(wpm);
        entry.setCpm(cpm);
        entry.setAccuracy(accuracy);
        entry.setRecordId(recordId);
        entryRepository.save(entry);

        grantAchievement(userId, "first_practice", "初出茅庐", "完成第一次练习");
        // 中文类按 CPM 评速度，代码/词汇按 WPM
        int speed = "chinese".equals(type) || "chinese_char".equals(type) ? cpm : wpm;
        if (speed >= 60) {
            grantAchievement(userId, "speed_60", "快如闪电", "速度达到 60");
        }
        if (speed >= 80) {
            grantAchievement(userId, "speed_80", "键盘飞舞", "速度达到 80");
        }
        if (accuracy >= 100) {
            grantAchievement(userId, "accuracy_100", "完美主义", "完成一次 100% 正确率练习");
        }
        // 双语达人：代码与词汇两类都练过
        if ("code".equals(type) && entryRepository.countDistinctUsersByType("word") >= 0) {
            boolean hasWord = entryRepository.findAll().stream()
                    .anyMatch(e -> e.getUserId().equals(userId) && "word".equals(e.getType()));
            if (hasWord) {
                grantAchievement(userId, "polyglot", "双语达人", "代码与词汇练习都有涉猎");
            }
        }
        // 三全其美：代码、词汇、中文三类都练过
        if ("chinese".equals(type)) {
            boolean hasCode = entryRepository.existsByUserIdAndType(userId, "code");
            boolean hasWord = entryRepository.existsByUserIdAndType(userId, "word");
            if (hasCode && hasWord) {
                grantAchievement(userId, "trilingual", "三全其美", "代码、词汇与中文练习都有涉猎");
            }
        }
    }

    /** 排行榜：day 今日 / week 近 7 天 / all 全部 */
    public List<LeaderboardVO> leaderboard(String type, String subject, String period) {
        LocalDateTime since = switch (period == null ? "all" : period) {
            case "day" -> LocalDate.now().atStartOfDay();
            case "week" -> LocalDateTime.now().minusDays(7);
            default -> LocalDateTime.of(2000, 1, 1, 0, 0);
        };
        List<RankEntry> entries = entryRepository.findLeaderboard(
                since,
                type == null || type.isBlank() ? null : type,
                subject == null || subject.isBlank() ? null : subject,
                PageRequest.of(0, 50));
        List<LeaderboardVO> result = new ArrayList<>();
        int rank = 1;
        for (RankEntry e : entries) {
            result.add(new LeaderboardVO(rank++, e.getUserId(), e.getUsername(),
                    e.getWpm(), e.getCpm(), Math.round(e.getAccuracy() * 10) / 10.0,
                    e.getType(), e.getSubject(), e.getCreatedAt().toString()));
        }
        return result;
    }

    /** 每日打卡，返回连续天数 */
    public Map<String, Object> checkin(Long userId) {
        LocalDate today = LocalDate.now();
        Checkin exist = checkinRepository.findByUserIdAndCheckinDate(userId, today).orElse(null);
        if (exist != null) {
            return Map.of("alreadyChecked", true, "streakDays", exist.getStreakDays());
        }
        Checkin yesterday = checkinRepository.findByUserIdAndCheckinDate(userId, today.minusDays(1)).orElse(null);
        int streak = yesterday == null ? 1 : yesterday.getStreakDays() + 1;
        Checkin checkin = new Checkin();
        checkin.setUserId(userId);
        checkin.setCheckinDate(today);
        checkin.setStreakDays(streak);
        checkinRepository.save(checkin);

        if (streak >= 3) {
            grantAchievement(userId, "streak_3", "坚持不懈", "连续打卡 3 天");
        }
        if (streak >= 7) {
            grantAchievement(userId, "streak_7", "一周坚持", "连续打卡 7 天");
        }
        return Map.of("alreadyChecked", false, "streakDays", streak);
    }

    /** 我的打卡记录：当月日历 + 连续天数 */
    public Map<String, Object> myCheckin(Long userId) {
        LocalDate today = LocalDate.now();
        LocalDate monthStart = today.withDayOfMonth(1);
        List<Checkin> monthList = checkinRepository.findByUserIdAndCheckinDateBetween(
                userId, monthStart, today.withDayOfMonth(today.lengthOfMonth()));
        List<Checkin> recent = checkinRepository.findByUserIdOrderByCheckinDateDesc(
                userId, PageRequest.of(0, 60));

        int streak = 0;
        LocalDate cursor = today;
        for (Checkin c : recent) {
            if (c.getCheckinDate().equals(cursor)) {
                streak++;
                cursor = cursor.minusDays(1);
            } else if (c.getCheckinDate().isBefore(cursor)) {
                break;
            }
        }
        return Map.of(
                "checkedToday", checkinRepository.findByUserIdAndCheckinDate(userId, today).isPresent(),
                "streakDays", streak,
                "totalDays", checkinRepository.countByUserId(userId),
                "monthDays", monthList.stream().map(c -> c.getCheckinDate().getDayOfMonth()).toList());
    }

    /** 我的成就 */
    public List<Map<String, Object>> myAchievements(Long userId) {
        List<Map<String, Object>> result = new ArrayList<>();
        for (Achievement a : achievementRepository.findByUserIdOrderByObtainedAtDesc(userId)) {
            result.add(Map.of(
                    "code", a.getCode(),
                    "name", a.getName(),
                    "description", a.getDescription(),
                    "obtainedAt", a.getObtainedAt().toString()));
        }
        return result;
    }

    private void grantAchievement(Long userId, String code, String name, String desc) {
        if (achievementRepository.existsByUserIdAndCode(userId, code)) {
            return;
        }
        Achievement a = new Achievement();
        a.setUserId(userId);
        a.setCode(code);
        a.setName(name);
        a.setDescription(desc);
        achievementRepository.save(a);
    }
}
