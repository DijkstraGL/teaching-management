package com.teaching.service.impl;

import com.teaching.common.PageResult;
import com.teaching.dao.StudentMapper;
import com.teaching.entity.Student;
import com.teaching.service.StudentService;
import org.springframework.stereotype.Service;

@Service
public class StudentServiceImpl implements StudentService {
    private final StudentMapper studentMapper;

    public StudentServiceImpl(StudentMapper studentMapper) {
        this.studentMapper = studentMapper;
    }

    @Override
    public PageResult<Student> list(String keyword, int page, int pageSize) {
        int offset = (page - 1) * pageSize;
        return new PageResult<>(
            studentMapper.findAll(keyword, offset, pageSize),
            studentMapper.countFiltered(keyword),
            page, pageSize
        );
    }

    @Override
    public Student getById(Integer id) {
        Student s = studentMapper.findById(id);
        if (s == null) throw new IllegalArgumentException("学生不存在");
        return s;
    }

    @Override
    public void add(Student student) {
        if (studentMapper.countBySno(student.getSno()) > 0) {
            throw new IllegalArgumentException("学号 " + student.getSno() + " 已存在");
        }
        studentMapper.insert(student);
    }

    @Override
    public void update(Student student) {
        if (studentMapper.findById(student.getId()) == null)
            throw new IllegalArgumentException("学生不存在");
        studentMapper.update(student);
    }

    @Override
    public void delete(Integer id) {
        if (studentMapper.findById(id) == null)
            throw new IllegalArgumentException("学生不存在");
        studentMapper.deleteById(id);
    }
}
