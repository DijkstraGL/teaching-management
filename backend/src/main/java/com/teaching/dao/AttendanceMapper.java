package com.teaching.dao;

import com.teaching.entity.Attendance;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface AttendanceMapper {
    List<Attendance> findAll(@Param("date") String date,
                             @Param("offset") int offset, @Param("limit") int limit);
    long countFiltered(@Param("date") String date);
    Attendance findById(@Param("id") Integer id);
    int insert(Attendance attendance);
    int update(Attendance attendance);
    int deleteById(@Param("id") Integer id);
    int count();
    int countByStatus(@Param("status") String status);
}
