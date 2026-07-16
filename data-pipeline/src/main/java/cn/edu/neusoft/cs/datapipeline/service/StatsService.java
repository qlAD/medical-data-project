package cn.edu.neusoft.cs.datapipeline.service;

import cn.edu.neusoft.cs.datapipeline.model.Disease;
import cn.edu.neusoft.cs.datapipeline.model.Drug;
import cn.edu.neusoft.cs.datapipeline.model.Hospital;
import cn.edu.neusoft.cs.datapipeline.stats.AnalysisText;
import cn.edu.neusoft.cs.datapipeline.stats.DiseaseStats;
import cn.edu.neusoft.cs.datapipeline.stats.DrugStats;
import cn.edu.neusoft.cs.datapipeline.stats.HospitalStats;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;

import java.util.List;
import java.util.Map;

public class StatsService {

    public record DiseaseStatsResult(
            Map<String, Long> department, Map<String, Double> subDepartment,
            Map<String, Long> symptom, Map<String, Double> cureWay,
            Map<String, Double> insurance, Map<String, Long> curedProb,
            List<String> analysis,
            Map<String, Double> fatalByDept, Map<String, Double> chronicByDept,
            Map<String, Double> infectiousByIns) {
    }

    public record DrugStatsResult(
            Map<String, Long> insuranceLevel, Map<String, Double> dosageForm,
            Map<String, Double> chineseMedicine, Map<String, Double> injection,
            Map<String, Long> manufacturer, Map<String, Double> insuranceCategory,
            Map<String, Double> chineseMedByInsLevel, Map<String, Double> injectionByInsLevel,
            List<String> analysis) {
    }

    public record HospitalStatsResult(
            Map<String, Long> level, Map<String, Double> type,
            Map<String, Long> province, Map<String, Double> gradeA,
            Map<String, Double> keyDept, Map<String, Double> teaching,
            Map<String, Double> gradeAByProvince, Map<String, Double> teachingByLevel,
            List<String> analysis) {
    }

    @Cacheable(value = "stats", key = "'disease'")
    public DiseaseStatsResult diseaseStats(List<Disease> data) {
        var dept = DiseaseStats.byDepartment(data);
        var subDept = DiseaseStats.bySubDepartment(data);
        var symptom = DiseaseStats.bySymptom(data);
        var cureWay = DiseaseStats.byCureWay(data);
        var insurance = DiseaseStats.byInsurance(data);
        var curedProb = DiseaseStats.byCuredProbRange(data);
        var analysis = AnalysisText.disease(dept, subDept, symptom, cureWay, insurance, curedProb);
        return new DiseaseStatsResult(dept, subDept, symptom, cureWay, insurance, curedProb, analysis,
                DiseaseStats.fatalByDepartment(data), DiseaseStats.chronicByDepartment(data),
                DiseaseStats.infectiousByInsurance(data));
    }

    @Cacheable(value = "stats", key = "'drug'")
    public DrugStatsResult drugStats(List<Drug> data) {
        var insuranceLevel = DrugStats.byInsuranceLevel(data);
        var dosageForm = DrugStats.byDosageForm(data);
        var chineseMedicine = DrugStats.byChineseMedicine(data);
        var injection = DrugStats.byInjection(data);
        var manufacturer = DrugStats.byManufacturer(data);
        var insuranceCategory = DrugStats.byInsuranceCategory(data);
        var chineseMedByInsLevel = DrugStats.chineseMedByInsuranceLevel(data);
        var injectionByInsLevel = DrugStats.injectionByInsuranceLevel(data);
        var analysis = AnalysisText.drug(insuranceLevel, dosageForm, chineseMedicine, injection,
                manufacturer, insuranceCategory);
        return new DrugStatsResult(insuranceLevel, dosageForm, chineseMedicine, injection,
                manufacturer, insuranceCategory, chineseMedByInsLevel, injectionByInsLevel, analysis);
    }

    @Cacheable(value = "stats", key = "'hospital'")
    public HospitalStatsResult hospitalStats(List<Hospital> data) {
        var level = HospitalStats.byLevel(data);
        var type = HospitalStats.byType(data);
        var province = HospitalStats.byProvince(data);
        var gradeA = HospitalStats.byGradeA(data);
        var keyDept = HospitalStats.byKeyDept(data);
        var teaching = HospitalStats.byTeaching(data);
        var gradeAByProvince = HospitalStats.gradeAByProvince(data);
        var teachingByLevel = HospitalStats.teachingByLevel(data);
        var analysis = AnalysisText.hospital(level, type, province, gradeA, keyDept, teaching);
        return new HospitalStatsResult(level, type, province, gradeA, keyDept, teaching,
                gradeAByProvince, teachingByLevel, analysis);
    }

    @CacheEvict(value = "stats", allEntries = true)
    public void clearCache() {
    }
}
