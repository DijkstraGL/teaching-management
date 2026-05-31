package com.teaching.controller;

import com.teaching.common.Result;
import com.teaching.entity.OperationLog;
import com.teaching.service.LogStatisticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;
import java.util.Map;

@Tag(name = "日志统计")
@RestController
@RequestMapping("/api/statistics/log")
public class LogStatisticsController {
    private final LogStatisticsService logStatisticsService;

    public LogStatisticsController(LogStatisticsService logStatisticsService) {
        this.logStatisticsService = logStatisticsService;
    }

    @Operation(summary = "日志统计概览")
    @GetMapping("/overview")
    public Result<Map<String, Object>> overview() {
        return Result.ok(logStatisticsService.overview());
    }

    @Operation(summary = "按模块分布")
    @GetMapping("/module-distribution")
    public Result<List<Map<String, Object>>> moduleDistribution() {
        return Result.ok(logStatisticsService.moduleDistribution());
    }

    @Operation(summary = "按操作类型分布")
    @GetMapping("/action-distribution")
    public Result<List<Map<String, Object>>> actionDistribution() {
        return Result.ok(logStatisticsService.actionDistribution());
    }

    @Operation(summary = "用户操作统计")
    @GetMapping("/user-stats")
    public Result<List<Map<String, Object>>> userStats() {
        return Result.ok(logStatisticsService.userOperationStats());
    }

    @Operation(summary = "每日操作趋势")
    @GetMapping("/daily-trend")
    public Result<List<Map<String, Object>>> dailyTrend(@RequestParam(defaultValue = "7") int days) {
        return Result.ok(logStatisticsService.dailyTrend(days));
    }

    @Operation(summary = "最近操作记录")
    @GetMapping("/recent")
    public Result<List<OperationLog>> recent(@RequestParam(defaultValue = "20") int limit) {
        return Result.ok(logStatisticsService.recentLogs(limit));
    }
}
