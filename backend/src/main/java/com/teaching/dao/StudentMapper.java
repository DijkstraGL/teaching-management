package com.teaching.dao;

import com.teaching.entity.Student;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

@Mapper
public interface StudentMapper {
    List<Student> findAll(@Param("keyword") String keyword,
                          @Param("offset") int offset, @Param("limit") int limit);
    long countFiltered(@Param("keyword") String keyword);
    Student findById(@Param("id") Integer id);
    int insert(Student student);
    int update(Student student);
    int deleteById(@Param("id") Integer id);
    int count();
    int countBySno(@Param("sno") String sno);
    List<Map<String, Object>> countByGender();
    List<Map<String, Object>> countByClassName();
}
