package com.teaching.service.impl;

import com.teaching.dao.AttendanceMapper;
import com.teaching.dao.CourseMapper;
import com.teaching.dao.ScoreMapper;
import com.teaching.dao.StudentMapper;
import com.teaching.dao.TeacherMapper;
import com.teaching.service.DashboardService;
import com.teaching.service.ScoreService;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class DashboardServiceImpl implements DashboardService {
    private final StudentMapper studentMapper;
    private final TeacherMapper teacherMapper;
    private final CourseMapper courseMapper;
    private final AttendanceMapper attendanceMapper;
    private final ScoreService scoreService;

    public DashboardServiceImpl(StudentMapper studentMapper, TeacherMapper teacherMapper,
            CourseMapper courseMapper, AttendanceMapper attendanceMapper, ScoreService scoreService) {
        this.studentMapper = studentMapper;
        this.teacherMapper = teacherMapper;
        this.courseMapper = courseMapper;
        this.attendanceMapper = attendanceMapper;
        this.scoreService = scoreService;
    }

    @Override
    public Map<String, Object> stats() {
        int totalAttendance = attendanceMapper.count();
        int presentCount = attendanceMapper.countByStatus("出勤");
        int attendanceRate = totalAttendance == 0 ? 0
                : (int) Math.round(presentCount * 100.0 / totalAttendance);

        Map<String, Object> map = new LinkedHashMap<>();
        map.put("studentCount", studentMapper.count());
        map.put("teacherCount", teacherMapper.count());
        map.put("courseCount", courseMapper.count());
        map.put("attendanceRate", attendanceRate);
        return map;
    }

    @Override
    public List<Map<String, Object>> scoreDistribution() {
        return scoreService.scoreDistribution();
    }

    @Override
    public List<Map<String, Object>> courseAvgScores() {
        return scoreService.courseAvgScores();
    }
}
