package cn.edu.neusoft.cs.datapipeline.stats;

import cn.edu.neusoft.cs.datapipeline.support.Constants;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class AnalysisText {
    private AnalysisText() {
    }

    public static List<String> disease(Map<String, Long> dept, Map<String, Double> subDept,
                                       Map<String, Long> symptom, Map<String, Double> cureWay,
                                       Map<String, Double> insurance, Map<String, Long> curedProb) {
        var list = new ArrayList<String>(Constants.CHART_COUNT);
        list.add(analyzeDepartment(dept));
        list.add(analyzeSubDepartment(subDept));
        list.add(analyzeSymptom(symptom));
        list.add(analyzeCureWay(cureWay));
        list.add(analyzeInsurance(insurance));
        list.add(analyzeCuredProb(curedProb));
        return list;
    }

    private static String analyzeDepartment(Map<String, Long> dept) {
        if (dept == null || dept.isEmpty()) {
            return "暂无科室分布数据。";
        }
        var entries = dept.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed()).toList();
        long total = dept.values().stream().mapToLong(Long::longValue).sum();
        var top = entries.get(0);
        var sb = new StringBuilder(String.format("科室 [%s] 包含疾病最多（%d 种），占总数的 %.1f%%，是疾病谱系中的核心方向。",
                top.getKey(), top.getValue(), total > 0 ? top.getValue() * 100.0 / total : 0));
        if (entries.size() >= 3) {
            sb.append(String.format("其次为 [%s]（%d 种）和 [%s]（%d 种）。",
                    entries.get(1).getKey(), entries.get(1).getValue(),
                    entries.get(2).getKey(), entries.get(2).getValue()));
        }
        sb.append(String.format("共覆盖 %d 个科室。", entries.size()));
        return sb.toString();
    }

    private static String analyzeSubDepartment(Map<String, Double> subDept) {
        if (subDept == null || subDept.isEmpty()) {
            return "暂无子科室数据。";
        }
        var entries = subDept.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed()).toList();
        var top = entries.get(0);
        return String.format("子科室 [%s] 占比最高（%.1f%%），反映了该细分方向的疾病集中度较高。共包含 %d 个子科室。",
                top.getKey(), top.getValue(), entries.size());
    }

    private static String analyzeSymptom(Map<String, Long> symptom) {
        if (symptom == null || symptom.isEmpty()) {
            return "暂无症候关键词数据。";
        }
        var entries = symptom.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed()).limit(5).toList();
        var sb = new StringBuilder("最常见的症状关键词为：");
        for (int i = 0; i < entries.size(); i++) {
            if (i > 0) {
                sb.append("、");
            }
            sb.append(String.format("[%s]（%d 次）", entries.get(i).getKey(), entries.get(i).getValue()));
        }
        sb.append("，这些症状在临床初筛中具有较高参考价值。");
        return sb.toString();
    }

    private static String analyzeCureWay(Map<String, Double> cureWay) {
        if (cureWay == null || cureWay.isEmpty()) {
            return "暂无治疗方式数据。";
        }
        var entries = cureWay.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed()).limit(3).toList();
        var sb = new StringBuilder(String.format("治疗方式中 [%s] 占比最高（%.1f%%），是当前的主要治疗手段。",
                entries.get(0).getKey(), entries.get(0).getValue()));
        if (entries.size() >= 2) {
            sb.append(String.format("其次为 [%s]（%.1f%%）", entries.get(1).getKey(), entries.get(1).getValue()));
        }
        if (entries.size() >= 3) {
            sb.append(String.format("和 [%s]（%.1f%%）", entries.get(2).getKey(), entries.get(2).getValue()));
        }
        sb.append("。");
        return sb.toString();
    }

    private static String analyzeInsurance(Map<String, Double> insurance) {
        if (insurance == null || insurance.isEmpty()) {
            return "暂无医保状态数据。";
        }
        double covered = Math.max(insurance.getOrDefault("医保", 0.0),
                insurance.getOrDefault("是", 0.0));
        double selfPay = insurance.entrySet().stream()
                .filter(e -> !"医保".equals(e.getKey()) && !"是".equals(e.getKey()))
                .mapToDouble(Map.Entry::getValue).sum();
        var level = covered >= 70 ? "较高" : covered >= 40 ? "一般" : "有待提升";
        return String.format("医保覆盖疾病占比 %.1f%%，自费占比 %.1f%%，医疗保障体系覆盖程度%s。", covered, selfPay, level);
    }

    private static String analyzeCuredProb(Map<String, Long> curedProb) {
        if (curedProb == null || curedProb.isEmpty()) return "暂无治愈概率数据。";
        long total = curedProb.values().stream().mapToLong(Long::longValue).sum();
        if (total == 0) return "暂无治愈概率数据。";
        long high = curedProb.getOrDefault("60-80%", 0L) + curedProb.getOrDefault("80-100%", 0L);
        long low = curedProb.getOrDefault("0-20%", 0L) + curedProb.getOrDefault("20-40%", 0L);
        int highPct = (int) Math.round(high * 100.0 / total);
        int lowPct = (int) Math.round(low * 100.0 / total);
        return String.format("约 %d%% 的疾病治愈概率在 60%% 以上；但仍有 %d%% 的疾病治愈概率低于 40%%，需关注难治性疾病的诊疗资源投入。",
                highPct, lowPct);
    }

    public static List<String> drug(Map<String, Long> insuranceLevel, Map<String, Double> dosageForm,
                                    Map<String, Double> chineseMedicine, Map<String, Double> injection,
                                    Map<String, Long> manufacturer, Map<String, Double> insuranceCategory) {
        var list = new ArrayList<String>(Constants.CHART_COUNT);
        list.add(analyzeInsuranceLevel(insuranceLevel));
        list.add(analyzeDosageForm(dosageForm));
        list.add(analyzeChineseMedicine(chineseMedicine));
        list.add(analyzeInjection(injection));
        list.add(analyzeManufacturer(manufacturer));
        list.add(analyzeInsuranceCategory(insuranceCategory));
        return list;
    }

    public static List<String> hospital(Map<String, Long> level, Map<String, Double> type,
                                        Map<String, Long> province, Map<String, Double> gradeA,
                                        Map<String, Double> keyDept, Map<String, Double> teaching) {
        var list = new ArrayList<String>(Constants.CHART_COUNT);
        list.add(analyzeLevel(level));
        list.add(analyzeType(type));
        list.add(analyzeProvince(province));
        list.add(analyzeGradeA(gradeA));
        list.add(analyzeKeyDept(keyDept));
        list.add(analyzeTeaching(teaching));
        return list;
    }

    private static String analyzeInsuranceLevel(Map<String, Long> data) {
        if (data == null || data.isEmpty()) return "暂无医保等级数据。";
        long total = data.values().stream().mapToLong(Long::longValue).sum();
        long a = data.getOrDefault("甲", 0L);
        long b = data.getOrDefault("乙", 0L);
        long c = data.getOrDefault("丙", 0L);
        double abPct = (a + b) * 100.0 / total;
        var level = abPct >= 80 ? "医保目录对基本药物的覆盖较为充分" : abPct >= 60 ? "医保目录覆盖面一般" : "医保目录覆盖面偏低，丙类（自费）药品占比较高，患者自付压力较大";
        return String.format("甲类 %d 种、乙类 %d 种，合计占 %.1f%%，%s。丙类（自费）%d 种（%.1f%%），需关注罕见病及创新药的医保准入。",
                a, b, abPct, level, c, c * 100.0 / total);
    }

    private static String analyzeDosageForm(Map<String, Double> data) {
        if (data == null || data.isEmpty()) return "暂无剂型数据。";
        var top = data.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed()).limit(3).toList();
        var sb = new StringBuilder(String.format("剂型以 [%s] 为主（%.1f%%），", top.get(0).getKey(), top.get(0).getValue()));
        if (top.size() >= 2)
            sb.append(String.format("其次为 [%s]（%.1f%%）", top.get(1).getKey(), top.get(1).getValue()));
        sb.append("，口服制剂仍为临床首选。");
        return sb.toString();
    }

    private static String analyzeChineseMedicine(Map<String, Double> data) {
        if (data == null || data.isEmpty()) return "暂无中/西药数据。";
        double cm = data.getOrDefault("中成药", 0.0);
        var assessment = cm >= 40 ? "体现了中医药在药品目录中的重要地位"
                : cm >= 20 ? "中医药在部分治疗领域仍有独特优势"
                  : "以西药为主导，中医药品种有待丰富";
        return String.format("中成药占比 %.1f%%，西药占比 %.1f%%，%s。", cm, 100.0 - cm, assessment);
    }

    private static String analyzeInjection(Map<String, Double> data) {
        if (data == null || data.isEmpty()) return "暂无注射剂数据。";
        double inj = data.getOrDefault("注射剂", 0.0);
        var concern = inj >= 30 ? "注射剂比例偏高，需警惕临床过度输液风险，推动'能口服不肌注、能肌注不输液'的合理用药原则。"
                : inj >= 15 ? "注射剂占比适中，与口服制剂形成合理互补。"
                  : "以口服制剂为主，用药安全性较高。";
        return String.format("注射剂占比 %.1f%%，%s", inj, concern);
    }

    private static String analyzeManufacturer(Map<String, Long> data) {
        if (data == null || data.isEmpty()) return "暂无生产厂家数据。";
        long total = data.values().stream().mapToLong(Long::longValue).sum();
        var sorted = data.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed()).limit(3).toList();
        long top3 = sorted.stream().mapToLong(Map.Entry::getValue).sum();
        var concentration = top3 * 100.0 / total >= 30
                ? "产业集中度较高，头部企业主导市场"
                : "生产企业分散，市场竞争较为充分";
        return String.format("共 %d 家生产企业，前 3 家（%s、%s、%s）合计占比 %.1f%%，%s。",
                data.size(), sorted.get(0).getKey(), sorted.get(1).getKey(), sorted.get(2).getKey(),
                top3 * 100.0 / total, concentration);
    }

    private static String analyzeInsuranceCategory(Map<String, Double> data) {
        if (data == null || data.isEmpty()) return "暂无医保目录数据。";
        var top = data.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed()).findFirst().orElse(null);
        return String.format("医保目录以 [%s] 为主（%.1f%%），该类别在临床用药中覆盖面最广。",
                top.getKey(), top.getValue());
    }

    private static String analyzeLevel(Map<String, Long> data) {
        if (data == null || data.isEmpty()) return "暂无医院等级数据。";
        long total = data.values().stream().mapToLong(Long::longValue).sum();
        long tertiary = data.entrySet().stream()
                .filter(e -> e.getKey().startsWith("三级")).mapToLong(Map.Entry::getValue).sum();
        String assessment = tertiary * 100.0 / total <= 15
                ? "优质医疗资源（三级医院）相对稀缺，分级诊疗体系建设仍有提升空间"
                : "三级医院占比合理，但需警惕优质资源过度集中导致基层首诊率下降";
        return String.format("三级医院 %d 家（%.1f%%），%s。共覆盖 %d 个等级、%d 家机构。",
                tertiary, tertiary * 100.0 / total, assessment, data.size(), total);
    }

    private static String analyzeType(Map<String, Double> data) {
        if (data == null || data.isEmpty()) return "暂无医院类型数据。";
        var top = data.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed()).limit(2).toList();
        return String.format("医院类型以 [%s]（%.1f%%）和 [%s]（%.1f%%）为主，综合医院仍是医疗服务的主体。",
                top.get(0).getKey(), top.get(0).getValue(),
                top.size() > 1 ? top.get(1).getKey() : "其他", top.size() > 1 ? top.get(1).getValue() : 0.0);
    }

    private static String analyzeProvince(Map<String, Long> data) {
        if (data == null || data.isEmpty()) return "暂无省份数据。";
        long total = data.values().stream().mapToLong(Long::longValue).sum();
        var sorted = data.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed()).limit(3).toList();
        long top3 = sorted.stream().mapToLong(Map.Entry::getValue).sum();
        String comment = top3 * 100.0 / total >= 50
                ? "医疗资源地域分布不均较为突出，中西部地区可及性有待加强"
                : "医疗资源地域分布相对均衡";
        return String.format("[%s]（%d 家）、[%s]（%d 家）、[%s]（%d 家）位列前三，三省合计占 %.1f%%，%s。",
                sorted.get(0).getKey(), sorted.get(0).getValue(),
                sorted.get(1).getKey(), sorted.get(1).getValue(),
                sorted.get(2).getKey(), sorted.get(2).getValue(),
                top3 * 100.0 / total, comment);
    }

    private static String analyzeGradeA(Map<String, Double> data) {
        if (data == null || data.isEmpty()) return "暂无三甲数据。";
        double ga = data.getOrDefault("三甲", 0.0);
        String comment = ga <= 10 ? "三甲医院稀缺，患者向少数顶尖机构集中的就医格局明显"
                : "三甲医院在体系中发挥了技术引领作用，但需防范'虹吸效应'削弱基层医疗能力";
        return String.format("三甲医院占比 %.1f%%，%s。", ga, comment);
    }

    private static String analyzeKeyDept(Map<String, Double> data) {
        if (data == null || data.isEmpty()) return "暂无重点科室数据。";
        double kd = data.getOrDefault("有重点科室", 0.0);
        String comment = kd >= 50 ? "学科建设水平较高，专科服务能力覆盖较广"
                : kd >= 25 ? "重点学科覆盖面一般，部分专科能力有待加强"
                  : "重点学科严重不足，专科医疗服务能力亟待提升";
        return String.format("拥有重点科室的医院占比 %.1f%%，%s。", kd, comment);
    }

    private static String analyzeTeaching(Map<String, Double> data) {
        if (data == null || data.isEmpty()) return "暂无教学医院数据。";
        double t = data.getOrDefault("教学医院", 0.0);
        String comment = t >= 20 ? "医教研协同发展基础较好，有利于医学人才培养"
                : t >= 10 ? "教学医院规模适中，人才培养能力与临床服务基本匹配"
                  : "教学医院比例偏低，医学人才培养的临床基地储备不足";
        return String.format("教学医院占比 %.1f%%，%s。", t, comment);
    }
}
