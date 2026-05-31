package com.teaching.service.impl;

import com.teaching.dao.OperationLogMapper;
import com.teaching.entity.OperationLog;
import com.teaching.service.LogStatisticsService;
import org.springframework.stereotype.Service;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.*;

@Service
public class LogStatisticsServiceImpl implements LogStatisticsService {
    private final OperationLogMapper operationLogMapper;

    public LogStatisticsServiceImpl(OperationLogMapper operationLogMapper) {
        this.operationLogMapper = operationLogMapper;
    }

    @Override
    public Map<String, Object> overview() {
        LocalDate today = LocalDate.now();
        LocalDate weekStart = today.with(DayOfWeek.MONDAY);
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("totalCount", operationLogMapper.count());
        map.put("todayCount", operationLogMapper.countToday(today));
        map.put("weekCount", operationLogMapper.countThisWeek(weekStart));
        return map;
    }

    @Override
    public List<Map<String, Object>> moduleDistribution() {
        return operationLogMapper.countGroupByModule();
    }

    @Override
    public List<Map<String, Object>> actionDistribution() {
        return operationLogMapper.countGroupByAction();
    }

    @Override
    public List<Map<String, Object>> userOperationStats() {
        return operationLogMapper.countGroupByUsername();
    }

    @Override
    public List<Map<String, Object>> dailyTrend(int days) {
        return operationLogMapper.countGroupByDate(days);
    }

    @Override
    public List<OperationLog> recentLogs(int limit) {
        return operationLogMapper.findRecent(limit);
    }
}
