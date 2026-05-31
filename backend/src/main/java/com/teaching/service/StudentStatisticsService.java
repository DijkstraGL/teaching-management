package com.teaching.service;

import java.util.List;
import java.util.Map;

public interface StudentStatisticsService {
    Map<String, Object> overview();
    List<Map<String, Object>> genderDistribution();
    List<Map<String, Object>> classDistribution();
    List<Map<String, Object>> scoreDistribution();
    List<Map<String, Object>> studentScoreRanking();
}
