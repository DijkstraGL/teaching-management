package com.teaching.dao;

import com.teaching.entity.Score;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

@Mapper
public interface ScoreMapper {
    List<Score> findAll(@Param("course") String course, @Param("semester") String semester,
                        @Param("offset") int offset, @Param("limit") int limit);
    long countFiltered(@Param("course") String course, @Param("semester") String semester);
    Score findById(@Param("id") Integer id);
    int insert(Score score);
    int update(Score score);
    int deleteById(@Param("id") Integer id);
    int count();
    List<Integer> findAllScores();
    List<String> findDistinctCourses();
    List<String> findDistinctSemesters();
    List<Map<String, Object>> countGroupByRange();
    List<Map<String, Object>> studentAvgScores();
    List<Map<String, Object>> scoreDistribution();
    List<Map<String, Object>> courseAvgScores();
}
