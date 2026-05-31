package com.teaching.dao;

import com.teaching.entity.Teacher;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

@Mapper
public interface TeacherMapper {
    List<Teacher> findAll(@Param("keyword") String keyword,
                          @Param("offset") int offset, @Param("limit") int limit);
    long countFiltered(@Param("keyword") String keyword);
    Teacher findById(@Param("id") Integer id);
    int insert(Teacher teacher);
    int update(Teacher teacher);
    int deleteById(@Param("id") Integer id);
    int count();
    int countByTno(@Param("tno") String tno);
    List<Map<String, Object>> countByTitle();
    List<Map<String, Object>> countTeacherCourses();
}
