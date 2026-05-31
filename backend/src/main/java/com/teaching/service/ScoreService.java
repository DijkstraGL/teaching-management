package com.teaching.service;

import com.teaching.common.PageResult;
import com.teaching.entity.Score;
import java.util.List;
import java.util.Map;

public interface ScoreService {
    PageResult<Score> list(String course, String semester, int page, int pageSize);
    Score getById(Integer id);
    void add(Score score);
    void update(Score score);
    void delete(Integer id);
    List<Map<String, Object>> scoreDistribution();
    List<Map<String, Object>> courseAvgScores();
    Map<String, List<String>> options();
}
