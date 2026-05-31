package com.teaching.controller;

import com.teaching.common.LogOperation;
import com.teaching.common.PageResult;
import com.teaching.common.Result;
import com.teaching.entity.Score;
import com.teaching.service.ScoreService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@Tag(name = "成绩管理")
@RestController
@RequestMapping("/api/scores")
public class ScoreController {
    private final ScoreService scoreService;

    public ScoreController(ScoreService scoreService) {
        this.scoreService = scoreService;
    }

    @Operation(summary = "获取成绩列表")
    @GetMapping
    public Result<PageResult<Score>> list(@RequestParam(required = false) String course,
                                          @RequestParam(required = false) String semester,
                                          @RequestParam(defaultValue = "1") int page,
                                          @RequestParam(defaultValue = "10") int pageSize) {
        return Result.ok(scoreService.list(course, semester, page, pageSize));
    }

    @Operation(summary = "获取筛选选项")
    @GetMapping("/options")
    public Result<Map<String, List<String>>> options() {
        return Result.ok(scoreService.options());
    }

    @Operation(summary = "获取单条成绩")
    @GetMapping("/{id}")
    public Result<Score> getById(@PathVariable Integer id) {
        return Result.ok(scoreService.getById(id));
    }

    @LogOperation(module = "成绩管理", action = "新增")
    @Operation(summary = "录入成绩")
    @PostMapping
    public Result<?> add(@RequestBody Score score) {
        scoreService.add(score);
        return Result.ok(score);
    }

    @LogOperation(module = "成绩管理", action = "修改")
    @Operation(summary = "更新成绩")
    @PutMapping("/{id}")
    public Result<?> update(@PathVariable Integer id, @RequestBody Score score) {
        score.setId(id);
        scoreService.update(score);
        return Result.ok();
    }

    @LogOperation(module = "成绩管理", action = "删除")
    @Operation(summary = "删除成绩")
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Integer id) {
        scoreService.delete(id);
        return Result.ok();
    }
}
