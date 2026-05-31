package com.teaching.service;

import com.teaching.common.PageResult;
import com.teaching.entity.Course;

public interface CourseService {
    PageResult<Course> list(String keyword, int page, int pageSize);
    Course getById(Integer id);
    void add(Course course);
    void update(Course course);
    void delete(Integer id);
}
