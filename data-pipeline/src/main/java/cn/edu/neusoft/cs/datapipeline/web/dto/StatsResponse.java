package cn.edu.neusoft.cs.datapipeline.web.dto;

import java.util.List;
import java.util.Map;

public record StatsResponse(
        Map<String, Long> department,
        Map<String, Double> subDepartment,
        Map<String, Long> symptom,
        Map<String, Double> cureWay,
        Map<String, Double> insurance,
        Map<String, Long> curedProb,
        List<String> analysis
) {
}
