package com.teaching.service.impl;

import com.teaching.dao.TeacherMapper;
import com.teaching.service.TeacherStatisticsService;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class TeacherStatisticsServiceImpl implements TeacherStatisticsService {
    private final TeacherMapper teacherMapper;

    public TeacherStatisticsServiceImpl(TeacherMapper teacherMapper) {
        this.teacherMapper = teacherMapper;
    }

    @Override
    public Map<String, Object> overview() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("teacherCount", teacherMapper.count());
        return map;
    }

    @Override
    public List<Map<String, Object>> titleDistribution() {
        return teacherMapper.countByTitle();
    }

    @Override
    public List<Map<String, Object>> teacherCourseCount() {
        return teacherMapper.countTeacherCourses();
    }
}
