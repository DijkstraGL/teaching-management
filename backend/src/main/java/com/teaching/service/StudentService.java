package com.teaching.service;

import com.teaching.common.PageResult;
import com.teaching.entity.Student;

public interface StudentService {
    PageResult<Student> list(String keyword, int page, int pageSize);
    Student getById(Integer id);
    void add(Student student);
    void update(Student student);
    void delete(Integer id);
}
