package com.teaching.service;

import java.util.Map;

public interface DashboardService {
    Map<String, Object> stats();
    java.util.List<Map<String, Object>> scoreDistribution();
    java.util.List<Map<String, Object>> courseAvgScores();
}
