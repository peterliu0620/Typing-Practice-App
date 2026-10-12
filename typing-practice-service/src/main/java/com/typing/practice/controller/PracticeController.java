package com.typing.practice.controller;

import com.typing.common.Result;
import com.typing.common.UserContextFilter;
import com.typing.practice.dto.FinishSessionRequest;
import com.typing.practice.dto.StartSessionRequest;
import com.typing.practice.service.PracticeService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 练习接口。均需网关鉴权。
 */
@RestController
@RequestMapping("/api/practice")
public class PracticeController {

    private final PracticeService practiceService;

    public PracticeController(PracticeService practiceService) {
        this.practiceService = practiceService;
    }

    /** 开始会话 */
    @PostMapping("/sessions")
    public Result<Long> start(@Valid @RequestBody StartSessionRequest req) {
        Long userId = UserContextFilter.requireUserId();
        return Result.ok(practiceService.startSession(userId, req));
    }

    /** 提交成绩 */
    @PostMapping("/sessions/{id}/finish")
    public Result<Map<String, Object>> finish(@PathVariable Long id,
                                              @Valid @RequestBody FinishSessionRequest req,
                                              HttpServletRequest httpReq) {
        Long userId = UserContextFilter.requireUserId();
        String username = httpReq.getHeader(com.typing.common.AuthConstants.HEADER_USER_NAME);
        var result = practiceService.finishSession(userId, username, id, req);
        return Result.ok(Map.of(
                "record", result.getRecord(),
                "newBestWpm", result.isNewBestWpm(),
                "newMistakes", result.getNewMistakes(),
                "comment", result.getComment()));
    }

    /** 放弃会话 */
    @PostMapping("/sessions/{id}/abandon")
    public Result<Void> abandon(@PathVariable Long id) {
        Long userId = UserContextFilter.requireUserId();
        practiceService.abandonSession(userId, id);
        return Result.ok();
    }

    /** 成绩历史 */
    @GetMapping("/records")
    public Result<Map<String, Object>> records(@RequestParam(required = false) String type,
                                               @RequestParam(defaultValue = "0") int page,
                                               @RequestParam(defaultValue = "20") int size) {
        return Result.ok(practiceService.listRecords(UserContextFilter.requireUserId(), type, page, size));
    }

    /** 图表数据（最近 30 次） */
    @GetMapping("/records/chart")
    public Result<Map<String, Object>> chart(@RequestParam(defaultValue = "code") String type) {
        return Result.ok(practiceService.chartData(UserContextFilter.requireUserId(), type));
    }

    /** 错题本 */
    @GetMapping("/mistakes")
    public Result<Map<String, Object>> mistakes(@RequestParam(required = false) String type,
                                                @RequestParam(defaultValue = "0") int page,
                                                @RequestParam(defaultValue = "50") int size) {
        return Result.ok(practiceService.listMistakes(UserContextFilter.requireUserId(), type, page, size));
    }

    /** 标记错题重练通过 */
    @PostMapping("/mistakes/{id}/practiced")
    public Result<Void> mistakePracticed(@PathVariable Long id) {
        practiceService.markMistakePracticed(UserContextFilter.requireUserId(), id);
        return Result.ok();
    }

    /** 删除错题 */
    @DeleteMapping("/mistakes/{id}")
    public Result<Void> deleteMistake(@PathVariable Long id) {
        practiceService.deleteMistake(UserContextFilter.requireUserId(), id);
        return Result.ok();
    }

    /** 个人统计 */
    @GetMapping("/stats")
    public Result<com.typing.practice.dto.StatsVO> stats() {
        return Result.ok(practiceService.stats(UserContextFilter.requireUserId()));
    }
}
