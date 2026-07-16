package cn.edu.neusoft.cs.datapipeline.stats;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

public final class StatsUtil {
    public static final String UNKNOWN = "未知";

    private StatsUtil() {
    }

    public static String nonNull(String s) {
        return s == null || s.isBlank() ? UNKNOWN : s;
    }

    public static <V extends Number> LinkedHashMap<String, V> sortByValue(Map<String, V> map) {
        return map.entrySet().stream()
                .sorted(Map.Entry.comparingByValue(
                        (a, b) -> Double.compare(b.doubleValue(), a.doubleValue())))
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue,
                        (a, b) -> a, LinkedHashMap::new));
    }

    public static double pct(long part, long total) {
        return total == 0 ? 0.0 : Math.round(part * 10000.0 / total) / 100.0;
    }

    public static Map<String, Double> toProportion(Map<String, Long> counts) {
        long total = counts.values().stream().mapToLong(Long::longValue).sum();
        if (total == 0) {
            return new LinkedHashMap<>();
        }
        return counts.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .collect(Collectors.toMap(Map.Entry::getKey,
                        e -> pct(e.getValue(), total),
                        (a, b) -> a, LinkedHashMap::new));
    }

    public static Map<String, Long> topN(Map<String, Long> data, int n) {
        if (data.size() <= n) {
            return data;
        }
        var result = new LinkedHashMap<String, Long>();
        long other = 0;
        int i = 0;
        for (var e : data.entrySet()) {
            if (i++ < n) {
                result.put(e.getKey(), e.getValue());
            } else {
                other += e.getValue();
            }
        }
        if (other > 0) {
            result.put("其他(" + (data.size() - n) + ")", other);
        }
        return result;
    }

    public static Map<String, Double> topNDouble(Map<String, Double> data, int n) {
        if (data.size() <= n) {
            return data;
        }
        var result = new LinkedHashMap<String, Double>();
        double other = 0;
        int i = 0;
        for (var e : data.entrySet()) {
            if (i++ < n) {
                result.put(e.getKey(), e.getValue());
            } else {
                other += e.getValue();
            }
        }
        if (other > 0) {
            result.put("其他(" + (data.size() - n) + ")", other);
        }
        return result;
    }
}
