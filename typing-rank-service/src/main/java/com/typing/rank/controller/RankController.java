package com.typing.rank.controller;

import com.typing.common.Result;
import com.typing.common.UserContextFilter;
import com.typing.rank.dto.LeaderboardVO;
import com.typing.rank.service.RankService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 排行接口。/report 由练习服务内部调用；其余面向用户。
 */
@RestController
@RequestMapping("/api/rank")
public class RankController {

    private final RankService rankService;

    public RankController(RankService rankService) {
        this.rankService = rankService;
    }

    /**
     * 接收练习服务上报的成绩（内部接口，网关不放行登录校验，靠服务间调用）
     */
    @PostMapping("/report")
    public Result<Void> report(@RequestBody Map<String, Object> body) {
        rankService.report(
                ((Number) body.get("userId")).longValue(),
                (String) body.get("username"),
                (String) body.get("type"),
                (String) body.get("subject"),
                ((Number) body.get("wpm")).intValue(),
                body.get("cpm") == null ? 0 : ((Number) body.get("cpm")).intValue(),
                ((Number) body.get("accuracy")).doubleValue(),
                body.get("recordId") == null ? null : ((Number) body.get("recordId")).longValue());
        return Result.ok();
    }

    /** 排行榜（公开，无需登录） */
    @GetMapping("/leaderboard")
    public Result<List<LeaderboardVO>> leaderboard(@RequestParam(required = false) String type,
                                                   @RequestParam(required = false) String subject,
                                                   @RequestParam(defaultValue = "all") String period) {
        return Result.ok(rankService.leaderboard(type, subject, period));
    }

    /** 每日打卡 */
    @PostMapping("/checkin")
    public Result<Map<String, Object>> checkin() {
        return Result.ok(rankService.checkin(UserContextFilter.requireUserId()));
    }

    /** 我的打卡记录（公开日历接口：允许看自己的，需登录） */
    @GetMapping("/checkin/my")
    public Result<Map<String, Object>> myCheckin() {
        return Result.ok(rankService.myCheckin(UserContextFilter.requireUserId()));
    }

    /** 我的成就 */
    @GetMapping("/achievements/my")
    public Result<List<Map<String, Object>>> achievements() {
        return Result.ok(rankService.myAchievements(UserContextFilter.requireUserId()));
    }
}
