package cn.edu.neusoft.cs.datapipeline.stats;

import cn.edu.neusoft.cs.datapipeline.model.Disease;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("DiseaseStats 统计测试")
class DiseaseStatsTest {

    private final List<Disease> data = List.of(
            Disease.raw(1, "a", "感冒", "内科", "呼吸内科",
                    "desc", "病毒", "运动", "咳嗽；发热", "呼吸科", "药物；休息",
                    "一周", BigDecimal.valueOf(85), BigDecimal.valueOf(500),
                    "血常规", "维生素C", "肺炎", "医保", "常见", "飞沫",
                    "儿童", "宜清淡", "忌辛辣", "粥", "xxx"),
            Disease.raw(2, "b", "骨折", "外科", "骨科",
                    "desc", "外伤", "锻炼", "疼痛；肿胀", "骨科", "手术",
                    "三个月", BigDecimal.valueOf(70), BigDecimal.valueOf(5000),
                    "X光", "钙片", "无", "医保", "常见", "无传染性",
                    "成人", "宜补钙", "忌辛辣", "骨头汤", "xxx"),
            Disease.raw(3, "c", "肺癌", "内科", "呼吸内科",
                    "desc", "吸烟饮酒", null, "咳嗽；胸痛；发热", "呼吸科", "化疗；药物",
                    "长期", BigDecimal.valueOf(15), BigDecimal.valueOf(50000),
                    "CT", "靶向药", "呼吸衰竭", "自费", "罕见", "飞沫",
                    "老人", "宜清淡", "忌烟酒", "润肺汤", "xxx")
    );

    @Nested
    @DisplayName("byDepartment")
    class ByDepartment {
        @Test
        @DisplayName("内科 2 项，外科 1 项")
        void normal() {
            var r = DiseaseStats.byDepartment(data);
            assertEquals(2L, r.get("内科"));
            assertEquals(1L, r.get("外科"));
        }

        @Test
        @DisplayName("空列表返回空 Map")
        void empty() {
            assertTrue(DiseaseStats.byDepartment(List.of()).isEmpty());
        }
    }

    @Nested
    @DisplayName("bySubDepartment")
    class BySubDepartment {
        @Test
        @DisplayName("呼吸内科占 2/3，骨科占 1/3")
        void normal() {
            var r = DiseaseStats.bySubDepartment(data);
            assertTrue(r.get("呼吸内科") > 60);
            assertTrue(r.get("骨科") > 25);
        }

        @Test
        @DisplayName("空列表返回空 Map")
        void empty() {
            assertTrue(DiseaseStats.bySubDepartment(List.of()).isEmpty());
        }
    }

    @Nested
    @DisplayName("bySymptom")
    class BySymptom {
        @Test
        @DisplayName("发热出现 2 次")
        void normal() {
            var r = DiseaseStats.bySymptom(data);
            assertEquals(2L, r.get("发热"));
        }

        @Test
        @DisplayName("空症状返回空 Map")
        void empty() {
            var d = Disease.raw(1L, "a", "t", "内科", "呼吸内科",
                    "", "", "", "", "", "", "", null, null,
                    "", "", "", "", "", "", "", "", "", "", "");
            assertTrue(DiseaseStats.bySymptom(List.of(d)).isEmpty());
        }
    }

    @Nested
    @DisplayName("byCuredProbRange")
    class ByCuredProbRange {
        @Test
        @DisplayName("3 条数据分布在 3 个区间")
        void normal() {
            var r = DiseaseStats.byCuredProbRange(data);
            assertEquals(1L, r.get("80-100%"));
            assertEquals(1L, r.get("60-80%"));
            assertEquals(1L, r.get("0-20%"));
            assertEquals(0L, r.get("未知"));
        }

        @Test
        @DisplayName("所有区间初始值为 0")
        void allRanges() {
            var r = DiseaseStats.byCuredProbRange(data);
            assertEquals(6, r.size());
            assertTrue(r.containsKey("0-20%"));
            assertTrue(r.containsKey("80-100%"));
            assertTrue(r.containsKey("未知"));
        }
    }
}
