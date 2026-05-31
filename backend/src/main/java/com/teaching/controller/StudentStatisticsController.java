package com.teaching.controller;

import com.teaching.common.Result;
import com.teaching.service.StudentStatisticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;
import java.util.Map;

@Tag(name = "学生统计")
@RestController
@RequestMapping("/api/statistics/student")
public class StudentStatisticsController {
    private final StudentStatisticsService studentStatisticsService;

    public StudentStatisticsController(StudentStatisticsService studentStatisticsService) {
        this.studentStatisticsService = studentStatisticsService;
    }

    @Operation(summary = "学生统计概览")
    @GetMapping("/overview")
    public Result<Map<String, Object>> overview() {
        return Result.ok(studentStatisticsService.overview());
    }

    @Operation(summary = "按性别分布")
    @GetMapping("/gender-distribution")
    public Result<List<Map<String, Object>>> genderDistribution() {
        return Result.ok(studentStatisticsService.genderDistribution());
    }

    @Operation(summary = "按班级分布")
    @GetMapping("/class-distribution")
    public Result<List<Map<String, Object>>> classDistribution() {
        return Result.ok(studentStatisticsService.classDistribution());
    }

    @Operation(summary = "成绩分布")
    @GetMapping("/score-distribution")
    public Result<List<Map<String, Object>>> scoreDistribution() {
        return Result.ok(studentStatisticsService.scoreDistribution());
    }

    @Operation(summary = "学生平均分排行")
    @GetMapping("/score-ranking")
    public Result<List<Map<String, Object>>> scoreRanking() {
        return Result.ok(studentStatisticsService.studentScoreRanking());
    }
}
