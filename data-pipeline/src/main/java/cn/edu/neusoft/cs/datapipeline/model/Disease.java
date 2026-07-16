package cn.edu.neusoft.cs.datapipeline.model;

import cn.edu.neusoft.cs.datapipeline.inference.DiseaseFlags;
import cn.edu.neusoft.cs.datapipeline.sanitize.HtmlSanitizer;

import java.math.BigDecimal;

public record Disease(
        Long id,
        String categoryLevel1,
        String categoryLevel2,
        String name,
        String slug,
        String description,
        String cause,
        String prevent,
        String symptom,
        String cureDepartment,
        String cureWay,
        String cureLastTime,
        BigDecimal curedProb,
        BigDecimal costMoney,
        String checkItems,
        String recommendDrug,
        String complication,
        String medicalInsurance,
        String incidence,
        String transmissionRoute,
        String easyGet,
        String doEat,
        String notEat,
        String recommendEat,
        String dataSource,
        int fatalFlag,
        int smokingFlag,
        int drinkingFlag,
        int exerciseFlag,
        int infectiousFlag,
        int chronicFlag
) {
    public static Disease raw(
            long id, String slug, String name,
            String categoryLevel1, String categoryLevel2,
            String description, String cause, String prevent,
            String symptom, String cureDepartment, String cureWay,
            String cureLastTime, BigDecimal curedProb, BigDecimal costMoney,
            String checkItems, String recommendDrug, String complication,
            String medicalInsurance, String incidence, String transmissionRoute,
            String easyGet, String doEat, String notEat, String recommendEat,
            String dataSource) {
        return new Disease(id, categoryLevel1, categoryLevel2, name, slug,
                description, cause, prevent, symptom,
                cureDepartment, cureWay, cureLastTime,
                curedProb, costMoney, checkItems, recommendDrug, complication,
                medicalInsurance, incidence, transmissionRoute,
                easyGet, doEat, notEat, recommendEat, dataSource,
                0, 0, 0, 0, 0, 0);
    }

    public Disease withCleanedFields() {
        return new Disease(id, categoryLevel1, categoryLevel2, name, slug,
                HtmlSanitizer.clean(description),
                HtmlSanitizer.clean(cause),
                HtmlSanitizer.clean(prevent),
                HtmlSanitizer.clean(symptom),
                HtmlSanitizer.clean(cureDepartment),
                HtmlSanitizer.clean(cureWay),
                HtmlSanitizer.clean(cureLastTime),
                curedProb, costMoney,
                HtmlSanitizer.clean(checkItems),
                HtmlSanitizer.clean(recommendDrug),
                HtmlSanitizer.clean(complication),
                HtmlSanitizer.clean(medicalInsurance),
                HtmlSanitizer.clean(incidence),
                HtmlSanitizer.clean(transmissionRoute),
                HtmlSanitizer.clean(easyGet),
                HtmlSanitizer.clean(doEat),
                HtmlSanitizer.clean(notEat),
                HtmlSanitizer.clean(recommendEat),
                dataSource,
                0, 0, 0, 0, 0, 0);
    }

    public Disease withFlags() {
        return new Disease(id, categoryLevel1, categoryLevel2, name, slug,
                description, cause, prevent, symptom,
                cureDepartment, cureWay, cureLastTime,
                curedProb, costMoney, checkItems, recommendDrug, complication,
                medicalInsurance, incidence, transmissionRoute,
                easyGet, doEat, notEat, recommendEat, dataSource,
                DiseaseFlags.fatalFlag(curedProb, symptom),
                DiseaseFlags.smokingFlag(cause),
                DiseaseFlags.drinkingFlag(cause),
                DiseaseFlags.exerciseFlag(prevent),
                DiseaseFlags.infectiousFlag(transmissionRoute),
                DiseaseFlags.chronicFlag(cureLastTime));
    }
}
