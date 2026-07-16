package cn.edu.neusoft.cs.datapipeline.stats;

import cn.edu.neusoft.cs.datapipeline.model.Hospital;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static cn.edu.neusoft.cs.datapipeline.stats.StatsUtil.*;

public final class HospitalStats {
    private HospitalStats() {
    }

    public static Map<String, Long> byLevel(List<Hospital> list) {
        return sortByValue(list.stream()
                .collect(Collectors.groupingBy(
                        h -> nonNull(h.level()), Collectors.counting())));
    }

    public static Map<String, Double> byType(List<Hospital> list) {
        return toProportion(list.stream()
                .collect(Collectors.groupingBy(
                        h -> nonNull(h.hospitalType()), Collectors.counting())));
    }

    public static Map<String, Long> byProvince(List<Hospital> list) {
        return topN(sortByValue(list.stream()
                .collect(Collectors.groupingBy(
                        h -> nonNull(h.provinceCity()), Collectors.counting()))), 15);
    }

    public static Map<String, Double> byGradeA(List<Hospital> list) {
        return toProportion(list.stream()
                .collect(Collectors.groupingBy(
                        h -> h.gradeAFlag() == 1 ? "三甲" : "非三甲",
                        Collectors.counting())));
    }

    public static Map<String, Double> byKeyDept(List<Hospital> list) {
        return toProportion(list.stream()
                .collect(Collectors.groupingBy(
                        h -> h.hasKeyDeptFlag() == 1 ? "有重点科室" : "无重点科室",
                        Collectors.counting())));
    }

    public static Map<String, Double> byTeaching(List<Hospital> list) {
        return toProportion(list.stream()
                .collect(Collectors.groupingBy(
                        h -> h.teachingFlag() == 1 ? "教学医院" : "非教学医院",
                        Collectors.counting())));
    }

    public static Map<String, Double> gradeAByProvince(List<Hospital> list) {
        var provTotal = new HashMap<String, Long>();
        var provGradeA = new HashMap<String, Long>();
        for (var h : list) {
            var prov = nonNull(h.provinceCity());
            provTotal.merge(prov, 1L, Long::sum);
            if (h.gradeAFlag() == 1) {
                provGradeA.merge(prov, 1L, Long::sum);
            }
        }
        var result = new LinkedHashMap<String, Double>();
        for (var e : provTotal.entrySet()) {
            result.put(e.getKey(), pct(provGradeA.getOrDefault(e.getKey(), 0L), e.getValue()));
        }
        return topNDouble(sortByValue(result), 15);
    }

    public static Map<String, Double> teachingByLevel(List<Hospital> list) {
        var levelTotal = new HashMap<String, Long>();
        var levelTeaching = new HashMap<String, Long>();
        for (var h : list) {
            var level = nonNull(h.level());
            levelTotal.merge(level, 1L, Long::sum);
            if (h.teachingFlag() == 1) {
                levelTeaching.merge(level, 1L, Long::sum);
            }
        }
        var result = new LinkedHashMap<String, Double>();
        for (var e : levelTotal.entrySet()) {
            if (e.getValue() < 5) {
                continue;
            }
            result.put(e.getKey(), pct(levelTeaching.getOrDefault(e.getKey(), 0L), e.getValue()));
        }
        return sortByValue(result);
    }
}
