package com.teaching.service.impl;

import com.teaching.common.PageResult;
import com.teaching.dao.TeacherMapper;
import com.teaching.entity.Teacher;
import com.teaching.service.TeacherService;
import org.springframework.stereotype.Service;

@Service
public class TeacherServiceImpl implements TeacherService {
    private final TeacherMapper teacherMapper;

    public TeacherServiceImpl(TeacherMapper teacherMapper) {
        this.teacherMapper = teacherMapper;
    }

    @Override
    public PageResult<Teacher> list(String keyword, int page, int pageSize) {
        int offset = (page - 1) * pageSize;
        return new PageResult<>(
            teacherMapper.findAll(keyword, offset, pageSize),
            teacherMapper.countFiltered(keyword),
            page, pageSize
        );
    }

    @Override
    public Teacher getById(Integer id) {
        Teacher t = teacherMapper.findById(id);
        if (t == null) throw new IllegalArgumentException("教师不存在");
        return t;
    }

    @Override
    public void add(Teacher teacher) {
        if (teacherMapper.countByTno(teacher.getTno()) > 0) {
            throw new IllegalArgumentException("工号 " + teacher.getTno() + " 已存在");
        }
        teacherMapper.insert(teacher);
    }

    @Override
    public void update(Teacher teacher) {
        if (teacherMapper.findById(teacher.getId()) == null)
            throw new IllegalArgumentException("教师不存在");
        teacherMapper.update(teacher);
    }

    @Override
    public void delete(Integer id) {
        if (teacherMapper.findById(id) == null)
            throw new IllegalArgumentException("教师不存在");
        teacherMapper.deleteById(id);
    }
}
