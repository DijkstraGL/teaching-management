package com.teaching.service.impl;

import com.teaching.dao.ScoreMapper;
import com.teaching.dao.StudentMapper;
import com.teaching.service.StudentStatisticsService;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class StudentStatisticsServiceImpl implements StudentStatisticsService {
    private final StudentMapper studentMapper;
    private final ScoreMapper scoreMapper;

    public StudentStatisticsServiceImpl(StudentMapper studentMapper, ScoreMapper scoreMapper) {
        this.studentMapper = studentMapper;
        this.scoreMapper = scoreMapper;
    }

    @Override
    public Map<String, Object> overview() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("studentCount", studentMapper.count());
        return map;
    }

    @Override
    public List<Map<String, Object>> genderDistribution() {
        return studentMapper.countByGender();
    }

    @Override
    public List<Map<String, Object>> classDistribution() {
        return studentMapper.countByClassName();
    }

    @Override
    public List<Map<String, Object>> scoreDistribution() {
        return scoreMapper.countGroupByRange();
    }

    @Override
    public List<Map<String, Object>> studentScoreRanking() {
        return scoreMapper.studentAvgScores();
    }
}
