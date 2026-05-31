package com.teaching.controller;

import com.teaching.common.LogOperation;
import com.teaching.common.PageResult;
import com.teaching.common.Result;
import com.teaching.entity.Course;
import com.teaching.service.CourseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

@Tag(name = "课程管理")
@RestController
@RequestMapping("/api/courses")
public class CourseController {
    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    @Operation(summary = "获取课程列表")
    @GetMapping
    public Result<PageResult<Course>> list(@RequestParam(required = false) String keyword,
                                           @RequestParam(defaultValue = "1") int page,
                                           @RequestParam(defaultValue = "10") int pageSize) {
        return Result.ok(courseService.list(keyword, page, pageSize));
    }

    @Operation(summary = "获取单个课程")
    @GetMapping("/{id}")
    public Result<Course> getById(@PathVariable Integer id) {
        return Result.ok(courseService.getById(id));
    }

    @LogOperation(module = "课程管理", action = "新增")
    @Operation(summary = "新增课程")
    @PostMapping
    public Result<?> add(@RequestBody Course course) {
        courseService.add(course);
        return Result.ok(course);
    }

    @LogOperation(module = "课程管理", action = "修改")
    @Operation(summary = "更新课程")
    @PutMapping("/{id}")
    public Result<?> update(@PathVariable Integer id, @RequestBody Course course) {
        course.setId(id);
        courseService.update(course);
        return Result.ok();
    }

    @LogOperation(module = "课程管理", action = "删除")
    @Operation(summary = "删除课程")
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Integer id) {
        courseService.delete(id);
        return Result.ok();
    }
}
