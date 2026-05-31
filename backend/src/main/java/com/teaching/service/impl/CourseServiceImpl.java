package com.teaching.service.impl;

import com.teaching.common.PageResult;
import com.teaching.dao.CourseMapper;
import com.teaching.entity.Course;
import com.teaching.service.CourseService;
import org.springframework.stereotype.Service;

@Service
public class CourseServiceImpl implements CourseService {
    private final CourseMapper courseMapper;

    public CourseServiceImpl(CourseMapper courseMapper) {
        this.courseMapper = courseMapper;
    }

    @Override
    public PageResult<Course> list(String keyword, int page, int pageSize) {
        int offset = (page - 1) * pageSize;
        return new PageResult<>(
            courseMapper.findAll(keyword, offset, pageSize),
            courseMapper.countFiltered(keyword),
            page, pageSize
        );
    }

    @Override
    public Course getById(Integer id) {
        Course c = courseMapper.findById(id);
        if (c == null) throw new IllegalArgumentException("课程不存在");
        return c;
    }

    @Override
    public void add(Course course) {
        if (courseMapper.countByCno(course.getCno()) > 0) {
            throw new IllegalArgumentException("课程号 " + course.getCno() + " 已存在");
        }
        courseMapper.insert(course);
    }

    @Override
    public void update(Course course) {
        if (courseMapper.findById(course.getId()) == null)
            throw new IllegalArgumentException("课程不存在");
        courseMapper.update(course);
    }

    @Override
    public void delete(Integer id) {
        if (courseMapper.findById(id) == null)
            throw new IllegalArgumentException("课程不存在");
        courseMapper.deleteById(id);
    }
}
