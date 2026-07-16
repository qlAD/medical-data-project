package cn.edu.neusoft.cs.datapipeline.inference;

import cn.edu.neusoft.cs.datapipeline.support.Constants;

public final class DrugFlags {
    private DrugFlags() {
    }

    public static int insuranceFlag(String insuranceLevel) {
        return insuranceLevel != null && !insuranceLevel.isBlank() ? 1 : 0;
    }

    public static int classAFlag(String insuranceLevel) {
        return "甲".equals(insuranceLevel) ? 1 : 0;
    }

    public static int chineseMedicineFlag(String registrationName, String manufacturer) {
        var combined = (registrationName != null ? registrationName : "")
                + (manufacturer != null ? manufacturer : "");
        for (var kw : Constants.CHINESE_MEDICINE_KEYWORDS) {
            if (combined.contains(kw)) {
                return 1;
            }
        }
        return 0;
    }

    public static int injectionFlag(String dosageForm) {
        return dosageForm != null && dosageForm.contains(Constants.KW_INJECTION) ? 1 : 0;
    }

    public static int classCFlag(String insuranceLevel) {
        return "丙".equals(insuranceLevel) ? 1 : 0;
    }

    public static int brandedFlag(String brandName, String registrationName) {
        return brandName != null && !brandName.isBlank()
                && !brandName.equals(registrationName) ? 1 : 0;
    }
}
