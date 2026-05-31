package com.teaching.dao;

import com.teaching.entity.Course;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface CourseMapper {
    List<Course> findAll(@Param("keyword") String keyword,
                         @Param("offset") int offset, @Param("limit") int limit);
    long countFiltered(@Param("keyword") String keyword);
    Course findById(@Param("id") Integer id);
    int insert(Course course);
    int update(Course course);
    int deleteById(@Param("id") Integer id);
    int count();
    int countByCno(@Param("cno") String cno);
}
