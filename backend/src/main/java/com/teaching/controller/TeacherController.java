package com.teaching.controller;

import com.teaching.common.LogOperation;
import com.teaching.common.PageResult;
import com.teaching.common.Result;
import com.teaching.entity.Teacher;
import com.teaching.service.TeacherService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

@Tag(name = "教师管理")
@RestController
@RequestMapping("/api/teachers")
public class TeacherController {
    private final TeacherService teacherService;

    public TeacherController(TeacherService teacherService) {
        this.teacherService = teacherService;
    }

    @Operation(summary = "获取教师列表")
    @GetMapping
    public Result<PageResult<Teacher>> list(@RequestParam(required = false) String keyword,
                                            @RequestParam(defaultValue = "1") int page,
                                            @RequestParam(defaultValue = "10") int pageSize) {
        return Result.ok(teacherService.list(keyword, page, pageSize));
    }

    @Operation(summary = "获取单个教师")
    @GetMapping("/{id}")
    public Result<Teacher> getById(@PathVariable Integer id) {
        return Result.ok(teacherService.getById(id));
    }

    @LogOperation(module = "教师管理", action = "新增")
    @Operation(summary = "新增教师")
    @PostMapping
    public Result<?> add(@RequestBody Teacher teacher) {
        teacherService.add(teacher);
        return Result.ok(teacher);
    }

    @LogOperation(module = "教师管理", action = "修改")
    @Operation(summary = "更新教师")
    @PutMapping("/{id}")
    public Result<?> update(@PathVariable Integer id, @RequestBody Teacher teacher) {
        teacher.setId(id);
        teacherService.update(teacher);
        return Result.ok();
    }

    @LogOperation(module = "教师管理", action = "删除")
    @Operation(summary = "删除教师")
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Integer id) {
        teacherService.delete(id);
        return Result.ok();
    }
}
