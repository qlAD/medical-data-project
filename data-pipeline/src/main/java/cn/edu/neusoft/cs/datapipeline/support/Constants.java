package cn.edu.neusoft.cs.datapipeline.support;

import java.util.List;

public final class Constants {
    private Constants() {
    }

    public static final String DEFAULT_VALUE = "无";

    public static final int CHART_COUNT = 6;
    public static final int MAX_CHART_INDEX = 5;
    public static final int CHART_PNG_WIDTH = 800;
    public static final int CHART_PNG_HEIGHT = 600;
    public static final String CHART_FONT = "SansSerif";

    public static final List<String> CURED_PROB_RANGES = List.of(
            "0-20%", "20-40%", "40-60%", "60-80%", "80-100%");
    public static final String CURED_PROB_UNKNOWN = "未知";

    public static final List<String> DEATH_KEYWORDS = List.of(
            "死亡", "致命", "危及生命", "无法治愈", "致死", "低治愈率");
    public static final List<String> CHRONIC_KEYWORDS = List.of(
            "长期", "终身", "慢性", "数年", "迁延", "持续性");
    public static final List<String> CHINESE_MEDICINE_KEYWORDS = List.of(
            "丸", "胶囊", "颗粒", "制药", "中药");
    public static final String KW_INJECTION = "注射";
    public static final String KW_GRADE_A = "三级甲等";
    public static final String KW_GENERAL_HOSPITAL = "综合医院";
    public static final String KW_TEACHING = "教学";
    public static final String KW_AFFILIATED = "附属";
    public static final String KW_MEDICAL_COLLEGE = "医学院";
    public static final String KW_EMERGENCY = "急诊";
    public static final String KW_SURGERY = "外科";
    public static final String KW_NOT_INFECTIOUS = "无传染性";
}
