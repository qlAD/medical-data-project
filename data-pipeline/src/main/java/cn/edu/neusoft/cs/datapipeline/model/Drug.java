package cn.edu.neusoft.cs.datapipeline.model;

import cn.edu.neusoft.cs.datapipeline.inference.DrugFlags;

public record Drug(
        Long id,
        String slug,
        String registrationName,
        String brandName,
        String manufacturer,
        String approvalNumber,
        String dosageForm,
        String specification,
        String insuranceLevel,
        String insuranceCategory,
        String employeeCopay,
        String residentCopay,
        String packUnit,
        String packCount,
        String doseUnit,
        String drugCode,
        String dataSource,
        int insuranceFlag,
        int classAFlag,
        int chineseMedicineFlag,
        int injectionFlag,
        int classCFlag,
        int brandedFlag
) {
    public static Drug raw(long id, String slug, String registrationName,
                           String brandName, String manufacturer, String approvalNumber,
                           String dosageForm, String specification, String insuranceLevel,
                           String insuranceCategory, String employeeCopay, String residentCopay,
                           String packUnit, String packCount, String doseUnit, String drugCode,
                           String dataSource) {
        return new Drug(id, slug, registrationName, brandName, manufacturer,
                approvalNumber, dosageForm, specification, insuranceLevel,
                insuranceCategory, employeeCopay, residentCopay, packUnit, packCount,
                doseUnit, drugCode, dataSource, 0, 0, 0, 0, 0, 0);
    }

    public Drug withFlags() {
        return new Drug(id, slug, registrationName, brandName, manufacturer,
                approvalNumber, dosageForm, specification, insuranceLevel,
                insuranceCategory, employeeCopay, residentCopay, packUnit, packCount,
                doseUnit, drugCode, dataSource,
                DrugFlags.insuranceFlag(insuranceLevel),
                DrugFlags.classAFlag(insuranceLevel),
                DrugFlags.chineseMedicineFlag(registrationName, manufacturer),
                DrugFlags.injectionFlag(dosageForm),
                DrugFlags.classCFlag(insuranceLevel),
                DrugFlags.brandedFlag(brandName, registrationName));
    }
}
