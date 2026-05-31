package com.teaching.service;

import java.util.List;
import java.util.Map;

public interface TeacherStatisticsService {
    Map<String, Object> overview();
    List<Map<String, Object>> titleDistribution();
    List<Map<String, Object>> teacherCourseCount();
}
