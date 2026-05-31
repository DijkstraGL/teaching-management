package com.teaching.controller;

import com.teaching.common.Result;
import com.teaching.service.TeacherStatisticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;
import java.util.Map;

@Tag(name = "教师统计")
@RestController
@RequestMapping("/api/statistics/teacher")
public class TeacherStatisticsController {
    private final TeacherStatisticsService teacherStatisticsService;

    public TeacherStatisticsController(TeacherStatisticsService teacherStatisticsService) {
        this.teacherStatisticsService = teacherStatisticsService;
    }

    @Operation(summary = "教师统计概览")
    @GetMapping("/overview")
    public Result<Map<String, Object>> overview() {
        return Result.ok(teacherStatisticsService.overview());
    }

    @Operation(summary = "按职称分布")
    @GetMapping("/title-distribution")
    public Result<List<Map<String, Object>>> titleDistribution() {
        return Result.ok(teacherStatisticsService.titleDistribution());
    }

    @Operation(summary = "教师课程数排行")
    @GetMapping("/course-count")
    public Result<List<Map<String, Object>>> courseCount() {
        return Result.ok(teacherStatisticsService.teacherCourseCount());
    }
}
