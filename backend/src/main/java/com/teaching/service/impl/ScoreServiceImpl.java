package com.teaching.service.impl;

import com.teaching.common.PageResult;
import com.teaching.dao.ScoreMapper;
import com.teaching.entity.Score;
import com.teaching.service.ScoreService;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class ScoreServiceImpl implements ScoreService {
    private final ScoreMapper scoreMapper;

    public ScoreServiceImpl(ScoreMapper scoreMapper) {
        this.scoreMapper = scoreMapper;
    }

    @Override
    public PageResult<Score> list(String course, String semester, int page, int pageSize) {
        int offset = (page - 1) * pageSize;
        return new PageResult<>(
            scoreMapper.findAll(course, semester, offset, pageSize),
            scoreMapper.countFiltered(course, semester),
            page, pageSize
        );
    }

    @Override
    public Score getById(Integer id) {
        Score s = scoreMapper.findById(id);
        if (s == null) throw new IllegalArgumentException("成绩记录不存在");
        return s;
    }

    @Override
    public void add(Score score) {
        scoreMapper.insert(score);
    }

    @Override
    public void update(Score score) {
        if (scoreMapper.findById(score.getId()) == null)
            throw new IllegalArgumentException("成绩记录不存在");
        scoreMapper.update(score);
    }

    @Override
    public void delete(Integer id) {
        if (scoreMapper.findById(id) == null)
            throw new IllegalArgumentException("成绩记录不存在");
        scoreMapper.deleteById(id);
    }

    @Override
    public List<Map<String, Object>> scoreDistribution() {
        return scoreMapper.scoreDistribution();
    }

    @Override
    public List<Map<String, Object>> courseAvgScores() {
        return scoreMapper.courseAvgScores();
    }

    @Override
    public Map<String, List<String>> options() {
        Map<String, List<String>> map = new LinkedHashMap<>();
        map.put("courses", scoreMapper.findDistinctCourses());
        map.put("semesters", scoreMapper.findDistinctSemesters());
        return map;
    }
}
