package cn.edu.neusoft.cs.datapipeline.inference;

import cn.edu.neusoft.cs.datapipeline.support.Constants;

import java.math.BigDecimal;

public final class DiseaseFlags {
    private DiseaseFlags() {
    }

    public static int fatalFlag(BigDecimal curedProb, String symptom) {
        if (curedProb != null && curedProb.compareTo(new BigDecimal("20")) <= 0) {
            return 1;
        }
        if (symptom != null) {
            for (var kw : Constants.DEATH_KEYWORDS) {
                if (symptom.contains(kw)) {
                    return 1;
                }
            }
        }
        return 0;
    }

    public static int smokingFlag(String cause) {
        return cause != null && cause.contains("吸烟") ? 1 : 0;
    }

    public static int drinkingFlag(String cause) {
        return cause != null && cause.contains("饮酒") ? 1 : 0;
    }

    public static int exerciseFlag(String prevent) {
        if (prevent == null) {
            return 0;
        }
        return (prevent.contains("运动") || prevent.contains("锻炼")) ? 1 : 0;
    }

    public static int infectiousFlag(String transmissionRoute) {
        if (transmissionRoute == null || transmissionRoute.isBlank()) {
            return 0;
        }
        return transmissionRoute.contains(Constants.KW_NOT_INFECTIOUS) ? 0 : 1;
    }

    public static int chronicFlag(String cureLastTime) {
        if (cureLastTime == null) {
            return 0;
        }
        for (var kw : Constants.CHRONIC_KEYWORDS) {
            if (cureLastTime.contains(kw)) {
                return 1;
            }
        }
        return 0;
    }
}
