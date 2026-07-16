package cn.edu.neusoft.cs.datapipeline.inference;

import cn.edu.neusoft.cs.datapipeline.support.Constants;

public final class HospitalFlags {
    private HospitalFlags() {
    }

    public static int gradeAFlag(String level) {
        return level != null && level.contains(Constants.KW_GRADE_A) ? 1 : 0;
    }

    public static int generalFlag(String hospitalType) {
        return hospitalType != null && hospitalType.contains(Constants.KW_GENERAL_HOSPITAL) ? 1 : 0;
    }

    public static int hasKeyDeptFlag(String keyDepartments) {
        return keyDepartments != null && !keyDepartments.isBlank() ? 1 : 0;
    }

    public static int emergencyFlag(String keyDepartments) {
        return keyDepartments != null && keyDepartments.contains(Constants.KW_EMERGENCY) ? 1 : 0;
    }

    public static int surgeryFlag(String keyDepartments) {
        return keyDepartments != null && keyDepartments.contains(Constants.KW_SURGERY) ? 1 : 0;
    }

    public static int teachingFlag(String name) {
        if (name == null) {
            return 0;
        }
        return (name.contains(Constants.KW_TEACHING)
                || name.contains(Constants.KW_AFFILIATED)
                || name.contains(Constants.KW_MEDICAL_COLLEGE)) ? 1 : 0;
    }
}
