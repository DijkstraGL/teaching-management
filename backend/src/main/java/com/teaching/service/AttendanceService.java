package com.teaching.service;

import com.teaching.common.PageResult;
import com.teaching.entity.Attendance;

public interface AttendanceService {
    PageResult<Attendance> list(String date, int page, int pageSize);
    Attendance getById(Integer id);
    void add(Attendance attendance);
    void update(Attendance attendance);
    void delete(Integer id);
}
