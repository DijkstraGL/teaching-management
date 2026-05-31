package com.teaching.service.impl;

import com.teaching.common.PageResult;
import com.teaching.dao.AttendanceMapper;
import com.teaching.entity.Attendance;
import com.teaching.service.AttendanceService;
import org.springframework.stereotype.Service;

@Service
public class AttendanceServiceImpl implements AttendanceService {
    private final AttendanceMapper attendanceMapper;

    public AttendanceServiceImpl(AttendanceMapper attendanceMapper) {
        this.attendanceMapper = attendanceMapper;
    }

    @Override
    public PageResult<Attendance> list(String date, int page, int pageSize) {
        int offset = (page - 1) * pageSize;
        return new PageResult<>(
            attendanceMapper.findAll(date, offset, pageSize),
            attendanceMapper.countFiltered(date),
            page, pageSize
        );
    }

    @Override
    public Attendance getById(Integer id) {
        Attendance a = attendanceMapper.findById(id);
        if (a == null) throw new IllegalArgumentException("考勤记录不存在");
        return a;
    }

    @Override
    public void add(Attendance attendance) {
        attendanceMapper.insert(attendance);
    }

    @Override
    public void update(Attendance attendance) {
        if (attendanceMapper.findById(attendance.getId()) == null)
            throw new IllegalArgumentException("考勤记录不存在");
        attendanceMapper.update(attendance);
    }

    @Override
    public void delete(Integer id) {
        if (attendanceMapper.findById(id) == null)
            throw new IllegalArgumentException("考勤记录不存在");
        attendanceMapper.deleteById(id);
    }
}
