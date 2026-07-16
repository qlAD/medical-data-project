package cn.edu.neusoft.cs.datapipeline.chart;

import cn.edu.neusoft.cs.datapipeline.service.StatsService;
import org.jfree.chart.JFreeChart;

public enum ChartSpec {
    DISEASE_0("disease", 0), DISEASE_1("disease", 1), DISEASE_2("disease", 2),
    DISEASE_3("disease", 3), DISEASE_4("disease", 4), DISEASE_5("disease", 5),
    DRUG_0("drug", 0), DRUG_1("drug", 1), DRUG_2("drug", 2),
    DRUG_3("drug", 3), DRUG_4("drug", 4), DRUG_5("drug", 5),
    HOSP_0("hospital", 0), HOSP_1("hospital", 1), HOSP_2("hospital", 2),
    HOSP_3("hospital", 3), HOSP_4("hospital", 4), HOSP_5("hospital", 5);

    private final String entity;
    private final int index;

    ChartSpec(String entity, int index) {
        this.entity = entity;
        this.index = index;
    }

    public static ChartSpec of(String entity, int index) {
        for (var spec : values()) {
            if (spec.entity.equals(entity) && spec.index == index) {
                return spec;
            }
        }
        throw new IllegalArgumentException("Unknown chart: " + entity + "/" + index);
    }

    public JFreeChart build(StatsService stats,
                            StatsService.DiseaseStatsResult d, StatsService.DrugStatsResult dr,
                            StatsService.HospitalStatsResult h) {
        return switch (this) {
            case DISEASE_0 -> ChartBuilder.bar("科室疾病数量分布", "科室", "数量", d.department());
            case DISEASE_1 -> ChartBuilder.hbar("子科室疾病数 Top15", "数量(%)", "子科室", d.subDepartment());
            case DISEASE_2 -> ChartBuilder.area("症状关键词频次 Top25", "关键词", "频次", d.symptom());
            case DISEASE_3 -> ChartBuilder.ring("治疗方式占比 Top12", d.cureWay());
            case DISEASE_4 -> ChartBuilder.pie("医保状态分布", d.insurance());
            case DISEASE_5 -> ChartBuilder.line("各科室致死疾病比例 Top15", "科室", "致死率(%)", d.fatalByDept());

            case DRUG_0 -> ChartBuilder.pie("医保等级分布", dr.insuranceLevel());
            case DRUG_1 -> ChartBuilder.hbar("剂型分布 Top15", "占比(%)", "剂型", dr.dosageForm());
            case DRUG_2 -> ChartBuilder.ring("中成药 vs 西药", dr.chineseMedicine());
            case DRUG_3 -> ChartBuilder.bar("注射剂 vs 非注射剂", "类别", "数量", dr.injection());
            case DRUG_4 -> ChartBuilder.line("各等级中成药占比", "医保等级", "中成药(%)", dr.chineseMedByInsLevel());
            case DRUG_5 -> ChartBuilder.area("医保目录药品 Top20", "目录", "占比(%)", dr.insuranceCategory());

            case HOSP_0 -> ChartBuilder.bar("医院等级分布", "等级", "数量", h.level());
            case HOSP_1 -> ChartBuilder.hbar("医院类型分布", "占比(%)", "类型", h.type());
            case HOSP_2 -> ChartBuilder.pie("省市医院分布 Top15", h.province());
            case HOSP_3 -> ChartBuilder.ring("三甲 vs 非三甲", h.gradeA());
            case HOSP_4 -> ChartBuilder.area("各省三甲占比 Top15", "省份", "三甲率(%)", h.gradeAByProvince());
            case HOSP_5 -> ChartBuilder.line("各等级教学医院率", "等级", "教学率(%)", h.teachingByLevel());
        };
    }
}
