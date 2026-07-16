package cn.edu.neusoft.cs.datapipeline.stats;

import cn.edu.neusoft.cs.datapipeline.model.Disease;
import cn.edu.neusoft.cs.datapipeline.support.Constants;

import java.util.*;
import java.util.stream.Collectors;

import static cn.edu.neusoft.cs.datapipeline.stats.StatsUtil.*;

public final class DiseaseStats {
    private DiseaseStats() {
    }

    public static Map<String, Long> byDepartment(List<Disease> list) {
        return sortByValue(list.stream()
                .collect(Collectors.groupingBy(
                        d -> nonNull(d.categoryLevel1()), Collectors.counting())));
    }

    public static Map<String, Double> bySubDepartment(List<Disease> list) {
        var counts = list.stream()
                .collect(Collectors.groupingBy(
                        d -> nonNull(d.categoryLevel2()), Collectors.counting()));
        return topNDouble(toProportion(counts), 15);
    }

    public static Map<String, Long> bySymptom(List<Disease> list) {
        var freq = new HashMap<String, Long>();
        for (var d : list) {
            if (d.symptom() == null || d.symptom().isBlank()) {
                continue;
            }
            for (var kw : d.symptom().split("[；;]")) {
                var t = kw.trim();
                if (!t.isEmpty()) {
                    freq.merge(t, 1L, Long::sum);
                }
            }
        }
        return topN(sortByValue(freq), 25);
    }

    public static Map<String, Double> byCureWay(List<Disease> list) {
        var counts = new HashMap<String, Long>();
        for (var d : list) {
            if (d.cureWay() == null || d.cureWay().isBlank()) {
                continue;
            }
            for (var w : d.cureWay().split("[；;]")) {
                var t = clean(w);
                if (!t.isEmpty() && t.length() >= 2) {
                    counts.merge(t, 1L, Long::sum);
                }
            }
        }
        return topNDouble(toProportion(counts), 12);
    }

    public static Map<String, Double> byInsurance(List<Disease> list) {
        var counts = list.stream()
                .collect(Collectors.groupingBy(
                        d -> nonNull(d.medicalInsurance()), Collectors.counting()));
        return toProportion(counts);
    }

    public static Map<String, Long> byCuredProbRange(List<Disease> list) {
        var result = new LinkedHashMap<String, Long>();
        for (var range : Constants.CURED_PROB_RANGES) {
            result.put(range, 0L);
        }
        result.put(Constants.CURED_PROB_UNKNOWN, 0L);
        for (var d : list) {
            var prob = d.curedProb();
            if (prob == null) {
                result.merge(Constants.CURED_PROB_UNKNOWN, 1L, Long::sum);
                continue;
            }
            double v = prob.doubleValue();
            String bucket = "80-100%";
            if (v < 20) {
                bucket = "0-20%";
            } else if (v < 40) {
                bucket = "20-40%";
            } else if (v < 60) {
                bucket = "40-60%";
            } else if (v < 80) {
                bucket = "60-80%";
            }
            result.merge(bucket, 1L, Long::sum);
        }
        return result;
    }

    public static Map<String, Double> fatalByDepartment(List<Disease> list) {
        return crossRatioByDepartment(list, d -> d.fatalFlag() == 1);
    }

    public static Map<String, Double> chronicByDepartment(List<Disease> list) {
        return crossRatioByDepartment(list, d -> d.chronicFlag() == 1);
    }

    public static Map<String, Double> infectiousByInsurance(List<Disease> list) {
        var insTotal = new HashMap<String, Long>();
        var insInf = new HashMap<String, Long>();
        for (var d : list) {
            var ins = normalizeInsurance(d.medicalInsurance());
            insTotal.merge(ins, 1L, Long::sum);
            if (d.infectiousFlag() == 1) {
                insInf.merge(ins, 1L, Long::sum);
            }
        }
        var result = new LinkedHashMap<String, Double>();
        for (var e : insTotal.entrySet()) {
            if (e.getValue() > 0) {
                result.put(e.getKey(), pct(insInf.getOrDefault(e.getKey(), 0L), e.getValue()));
            }
        }
        return result;
    }

    private static Map<String, Double> crossRatioByDepartment(
            List<Disease> list, java.util.function.Predicate<Disease> flag) {
        var deptTotal = new HashMap<String, Long>();
        var deptHit = new HashMap<String, Long>();
        for (var d : list) {
            var dept = nonNull(d.categoryLevel1());
            deptTotal.merge(dept, 1L, Long::sum);
            if (flag.test(d)) {
                deptHit.merge(dept, 1L, Long::sum);
            }
        }
        var result = new LinkedHashMap<String, Double>();
        for (var e : deptTotal.entrySet()) {
            result.put(e.getKey(), pct(deptHit.getOrDefault(e.getKey(), 0L), e.getValue()));
        }
        return topNDouble(sortByValue(result), 15);
    }

    static String clean(String s) {
        var t = s.trim();
        while (t.startsWith("，") || t.startsWith(",") || t.startsWith("；") || t.startsWith(";")) {
            t = t.substring(1).trim();
        }
        while (t.endsWith("，") || t.endsWith(",") || t.endsWith("；") || t.endsWith(";")) {
            t = t.substring(0, t.length() - 1).trim();
        }
        return t;
    }

    static String normalizeInsurance(String s) {
        if (s == null || s.isBlank()) {
            return UNKNOWN;
        }
        var t = s.trim();
        if (t.contains("医保") || "是".equals(t)) {
            return "医保";
        }
        if ("无".equals(t)) {
            return UNKNOWN;
        }
        return "自费";
    }
}
