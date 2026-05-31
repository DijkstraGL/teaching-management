package com.teaching.controller;

import com.teaching.common.Result;
import com.teaching.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;
import java.util.Map;

@Tag(name = "仪表盘")
@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {
    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @Operation(summary = "获取统计数据")
    @GetMapping("/stats")
    public Result<Map<String, Object>> stats() {
        return Result.ok(dashboardService.stats());
    }

    @Operation(summary = "获取成绩分布")
    @GetMapping("/score-distribution")
    public Result<List<Map<String, Object>>> scoreDistribution() {
        return Result.ok(dashboardService.scoreDistribution());
    }

    @Operation(summary = "获取课程平均分")
    @GetMapping("/course-avg")
    public Result<List<Map<String, Object>>> courseAvgScores() {
        return Result.ok(dashboardService.courseAvgScores());
    }
}
