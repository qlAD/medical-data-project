package cn.edu.neusoft.cs.datapipeline.stats;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("StatsUtil 共享统计工具测试")
class StatsUtilTest {

    private static LinkedHashMap<String, Long> counts(Object... kv) {
        var m = new LinkedHashMap<String, Long>();
        for (int i = 0; i < kv.length; i += 2) {
            m.put((String) kv[i], ((Number) kv[i + 1]).longValue());
        }
        return m;
    }

    @Nested
    @DisplayName("nonNull")
    class NonNull {
        @Test
        @DisplayName("null / 空白 → 未知")
        void blank() {
            assertEquals("未知", StatsUtil.nonNull(null));
            assertEquals("未知", StatsUtil.nonNull("   "));
        }

        @Test
        @DisplayName("非空原样返回")
        void value() {
            assertEquals("内科", StatsUtil.nonNull("内科"));
        }
    }

    @Nested
    @DisplayName("pct")
    class Pct {
        @Test
        @DisplayName("四舍五入到两位小数")
        void rounding() {
            assertEquals(25.0, StatsUtil.pct(1, 4));
            assertEquals(33.33, StatsUtil.pct(1, 3));
            assertEquals(66.67, StatsUtil.pct(2, 3));
        }

        @Test
        @DisplayName("除零返回 0")
        void zero() {
            assertEquals(0.0, StatsUtil.pct(5, 0));
        }
    }

    @Nested
    @DisplayName("sortByValue")
    class SortByValue {
        @Test
        @DisplayName("按值降序")
        void desc() {
            var sorted = StatsUtil.sortByValue(counts("a", 1, "b", 3, "c", 2));
            assertEquals(List.of("b", "c", "a"), List.copyOf(sorted.keySet()));
        }
    }

    @Nested
    @DisplayName("toProportion")
    class ToProportion {
        @Test
        @DisplayName("转百分比并降序")
        void proportion() {
            var p = StatsUtil.toProportion(counts("a", 3, "b", 1));
            assertEquals(75.0, p.get("a"));
            assertEquals(25.0, p.get("b"));
            assertEquals(List.of("a", "b"), List.copyOf(p.keySet()));
        }

        @Test
        @DisplayName("总数为 0 返回空 Map")
        void empty() {
            assertTrue(StatsUtil.toProportion(new LinkedHashMap<>()).isEmpty());
        }
    }

    @Nested
    @DisplayName("topN")
    class TopN {
        @Test
        @DisplayName("元素数 <= n 原样返回")
        void withinLimit() {
            var data = counts("a", 3, "b", 2);
            assertSame(data, StatsUtil.topN(data, 5));
        }

        @Test
        @DisplayName("超出部分折叠为 其他(k)")
        void overflow() {
            var data = counts("a", 5, "b", 3, "c", 2, "d", 1);
            var r = StatsUtil.topN(data, 2);
            assertEquals(5L, r.get("a"));
            assertEquals(3L, r.get("b"));
            assertEquals(3L, r.get("其他(2)")); // 2 + 1
            assertEquals(3, r.size());
        }
    }

    @Nested
    @DisplayName("topNDouble")
    class TopNDouble {
        @Test
        @DisplayName("超出部分折叠为 其他(k)")
        void overflow() {
            var data = new LinkedHashMap<String, Double>();
            data.put("a", 50.0);
            data.put("b", 30.0);
            data.put("c", 20.0);
            var r = StatsUtil.topNDouble(data, 1);
            assertEquals(50.0, r.get("a"));
            assertEquals(50.0, r.get("其他(2)"));
            assertEquals(2, r.size());
        }
    }

    @Test
    @DisplayName("UNKNOWN 常量为 未知")
    void unknownConstant() {
        assertEquals("未知", StatsUtil.UNKNOWN);
    }

    @Test
    @DisplayName("sortByValue 支持 Map 接口入参")
    void mapInterface() {
        Map<String, Integer> m = new LinkedHashMap<>();
        m.put("x", 2);
        m.put("y", 5);
        var sorted = StatsUtil.sortByValue(m);
        assertEquals(List.of("y", "x"), List.copyOf(sorted.keySet()));
    }
}
