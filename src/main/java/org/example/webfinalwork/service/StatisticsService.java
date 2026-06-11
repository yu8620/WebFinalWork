package org.example.webfinalwork.service;

import org.example.webfinalwork.mapper.PostMapper;
import org.example.webfinalwork.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class StatisticsService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private PostMapper postMapper;

    public List<String> getUserGrowthLabels() {
        return buildLast7DaysSeries().labels;
    }

    public List<Integer> getUserGrowthCounts() {
        return buildLast7DaysSeries().counts;
    }

    public List<Map<String, Object>> getBoardChartData() {
        List<Map<String, Object>> result = new ArrayList<>();
        for (Map<String, Object> row : postMapper.countPostsByBoard()) {
            Map<String, Object> item = new HashMap<>();
            item.put("name", row.get("board_name"));
            Object count = row.get("post_count");
            item.put("value", count instanceof Number ? ((Number) count).intValue() : 0);
            result.add(item);
        }
        return result;
    }

    private SeriesData buildLast7DaysSeries() {
        Map<LocalDate, Integer> countMap = new HashMap<>();
        for (Map<String, Object> row : userMapper.countNewUsersLast7Days()) {
            LocalDate date = toLocalDate(row.get("statDate"));
            Object cnt = row.get("cnt");
            if (date != null && cnt instanceof Number) {
                countMap.put(date, ((Number) cnt).intValue());
            }
        }

        List<String> labels = new ArrayList<>();
        List<Integer> counts = new ArrayList<>();
        LocalDate start = LocalDate.now().minusDays(6);
        for (int i = 0; i < 7; i++) {
            LocalDate day = start.plusDays(i);
            labels.add(day.getMonthValue() + "-" + day.getDayOfMonth());
            counts.add(countMap.getOrDefault(day, 0));
        }
        return new SeriesData(labels, counts);
    }

    private LocalDate toLocalDate(Object value) {
        if (value == null) return null;
        if (value instanceof LocalDate) return (LocalDate) value;
        if (value instanceof java.sql.Date) return ((java.sql.Date) value).toLocalDate();
        if (value instanceof java.util.Date) {
            return new java.sql.Date(((java.util.Date) value).getTime()).toLocalDate();
        }
        return LocalDate.parse(value.toString());
    }

    private record SeriesData(List<String> labels, List<Integer> counts) {}
}
