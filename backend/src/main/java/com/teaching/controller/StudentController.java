package com.teaching.controller;

import com.teaching.common.LogOperation;
import com.teaching.common.PageResult;
import com.teaching.common.Result;
import com.teaching.entity.Student;
import com.teaching.service.StudentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

@Tag(name = "学生管理")
@RestController
@RequestMapping("/api/students")
public class StudentController {
    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @Operation(summary = "获取学生列表")
    @GetMapping
    public Result<PageResult<Student>> list(@RequestParam(required = false) String keyword,
                                            @RequestParam(defaultValue = "1") int page,
                                            @RequestParam(defaultValue = "10") int pageSize) {
        return Result.ok(studentService.list(keyword, page, pageSize));
    }

    @Operation(summary = "获取单个学生")
    @GetMapping("/{id}")
    public Result<Student> getById(@PathVariable Integer id) {
        return Result.ok(studentService.getById(id));
    }

    @LogOperation(module = "学生管理", action = "新增")
    @Operation(summary = "新增学生")
    @PostMapping
    public Result<?> add(@RequestBody Student student) {
        studentService.add(student);
        return Result.ok(student);
    }

    @LogOperation(module = "学生管理", action = "修改")
    @Operation(summary = "更新学生")
    @PutMapping("/{id}")
    public Result<?> update(@PathVariable Integer id, @RequestBody Student student) {
        student.setId(id);
        studentService.update(student);
        return Result.ok();
    }

    @LogOperation(module = "学生管理", action = "删除")
    @Operation(summary = "删除学生")
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Integer id) {
        studentService.delete(id);
        return Result.ok();
    }
}
