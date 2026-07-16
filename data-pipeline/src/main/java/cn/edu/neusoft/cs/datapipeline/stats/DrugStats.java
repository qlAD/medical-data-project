package cn.edu.neusoft.cs.datapipeline.stats;

import cn.edu.neusoft.cs.datapipeline.model.Drug;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static cn.edu.neusoft.cs.datapipeline.stats.StatsUtil.*;

public final class DrugStats {
    private DrugStats() {
    }

    public static Map<String, Long> byInsuranceLevel(List<Drug> list) {
        return sortByValue(list.stream()
                .collect(Collectors.groupingBy(
                        d -> nonNull(d.insuranceLevel()), Collectors.counting())));
    }

    public static Map<String, Double> byDosageForm(List<Drug> list) {
        return topNDouble(toProportion(list.stream()
                .collect(Collectors.groupingBy(
                        d -> nonNull(d.dosageForm()), Collectors.counting()))), 15);
    }

    public static Map<String, Double> byChineseMedicine(List<Drug> list) {
        var counts = list.stream()
                .collect(Collectors.groupingBy(
                        d -> d.chineseMedicineFlag() == 1 ? "中成药" : "西药",
                        Collectors.counting()));
        return toProportion(counts);
    }

    public static Map<String, Double> byInjection(List<Drug> list) {
        var counts = list.stream()
                .collect(Collectors.groupingBy(
                        d -> d.injectionFlag() == 1 ? "注射剂" : "非注射剂",
                        Collectors.counting()));
        return toProportion(counts);
    }

    public static Map<String, Long> byManufacturer(List<Drug> list) {
        return topN(sortByValue(list.stream()
                .collect(Collectors.groupingBy(
                        d -> nonNull(d.manufacturer()), Collectors.counting()))), 20);
    }

    public static Map<String, Double> byInsuranceCategory(List<Drug> list) {
        return topNDouble(toProportion(list.stream()
                .collect(Collectors.groupingBy(
                        d -> nonNull(d.insuranceCategory()), Collectors.counting()))), 20);
    }

    public static Map<String, Double> chineseMedByInsuranceLevel(List<Drug> list) {
        return ratioByInsuranceLevel(list, d -> d.chineseMedicineFlag() == 1);
    }

    public static Map<String, Double> injectionByInsuranceLevel(List<Drug> list) {
        return ratioByInsuranceLevel(list, d -> d.injectionFlag() == 1);
    }

    private static Map<String, Double> ratioByInsuranceLevel(
            List<Drug> list, java.util.function.Predicate<Drug> flag) {
        var levelTotal = new HashMap<String, Long>();
        var levelHit = new HashMap<String, Long>();
        for (var d : list) {
            var level = nonNull(d.insuranceLevel());
            levelTotal.merge(level, 1L, Long::sum);
            if (flag.test(d)) {
                levelHit.merge(level, 1L, Long::sum);
            }
        }
        var result = new LinkedHashMap<String, Double>();
        for (var e : levelTotal.entrySet()) {
            result.put(e.getKey(), pct(levelHit.getOrDefault(e.getKey(), 0L), e.getValue()));
        }
        return result;
    }
}
