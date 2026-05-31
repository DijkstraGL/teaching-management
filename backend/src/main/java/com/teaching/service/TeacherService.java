package com.teaching.service;

import com.teaching.common.PageResult;
import com.teaching.entity.Teacher;

public interface TeacherService {
    PageResult<Teacher> list(String keyword, int page, int pageSize);
    Teacher getById(Integer id);
    void add(Teacher teacher);
    void update(Teacher teacher);
    void delete(Integer id);
}
