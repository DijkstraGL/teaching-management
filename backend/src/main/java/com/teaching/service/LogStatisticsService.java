package com.teaching.service;

import com.teaching.entity.OperationLog;
import java.util.List;
import java.util.Map;

public interface LogStatisticsService {
    Map<String, Object> overview();
    List<Map<String, Object>> moduleDistribution();
    List<Map<String, Object>> actionDistribution();
    List<Map<String, Object>> userOperationStats();
    List<Map<String, Object>> dailyTrend(int days);
    List<OperationLog> recentLogs(int limit);
}
