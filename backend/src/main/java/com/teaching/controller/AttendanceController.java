package com.teaching.controller;

import com.teaching.common.LogOperation;
import com.teaching.common.PageResult;
import com.teaching.common.Result;
import com.teaching.entity.Attendance;
import com.teaching.service.AttendanceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

@Tag(name = "考勤管理")
@RestController
@RequestMapping("/api/attendance")
public class AttendanceController {
    private final AttendanceService attendanceService;

    public AttendanceController(AttendanceService attendanceService) {
        this.attendanceService = attendanceService;
    }

    @Operation(summary = "获取考勤列表")
    @GetMapping
    public Result<PageResult<Attendance>> list(@RequestParam(required = false) String date,
                                               @RequestParam(defaultValue = "1") int page,
                                               @RequestParam(defaultValue = "10") int pageSize) {
        return Result.ok(attendanceService.list(date, page, pageSize));
    }

    @Operation(summary = "获取单条考勤")
    @GetMapping("/{id}")
    public Result<Attendance> getById(@PathVariable Integer id) {
        return Result.ok(attendanceService.getById(id));
    }

    @LogOperation(module = "考勤管理", action = "新增")
    @Operation(summary = "录入考勤")
    @PostMapping
    public Result<?> add(@RequestBody Attendance attendance) {
        attendanceService.add(attendance);
        return Result.ok(attendance);
    }

    @LogOperation(module = "考勤管理", action = "修改")
    @Operation(summary = "更新考勤")
    @PutMapping("/{id}")
    public Result<?> update(@PathVariable Integer id, @RequestBody Attendance attendance) {
        attendance.setId(id);
        attendanceService.update(attendance);
        return Result.ok();
    }

    @LogOperation(module = "考勤管理", action = "删除")
    @Operation(summary = "删除考勤")
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Integer id) {
        attendanceService.delete(id);
        return Result.ok();
    }
}
