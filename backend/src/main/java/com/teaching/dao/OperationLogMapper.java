package com.teaching.dao;

import com.teaching.entity.OperationLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Mapper
public interface OperationLogMapper {
    int insert(OperationLog log);
    int count();

    // 统计聚合查询
    List<Map<String, Object>> countGroupByModule();
    List<Map<String, Object>> countGroupByAction();
    List<Map<String, Object>> countGroupByUsername();
    List<Map<String, Object>> countGroupByDate(@Param("days") int days);
    List<OperationLog> findRecent(@Param("limit") int limit);

    // 分页查询（带可选筛选）
    List<OperationLog> findAll(@Param("module") String module,
                               @Param("username") String username,
                               @Param("startTime") String startTime,
                               @Param("endTime") String endTime,
                               @Param("offset") int offset,
                               @Param("limit") int limit);
    long countFiltered(@Param("module") String module,
                       @Param("username") String username,
                       @Param("startTime") String startTime,
                       @Param("endTime") String endTime);

    // 今日/本周统计（日期由 Java 端传入，避免 DB 时区不一致）
    long countToday(@Param("today") LocalDate today);
    long countThisWeek(@Param("weekStart") LocalDate weekStart);
}
