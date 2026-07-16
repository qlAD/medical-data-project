package cn.edu.neusoft.cs.datapipeline;

import cn.edu.neusoft.cs.datapipeline.service.PipelineService;
import cn.edu.neusoft.cs.datapipeline.service.StatsService;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@DisplayName("Spring 上下文与统计缓存")
class StatsCacheTest {

    @Autowired
    PipelineService pipeline;
    @Autowired
    StatsService stats;

    @Test
    @DisplayName("上下文正常加载")
    void contextLoads() {
        assertNotNull(pipeline);
        assertNotNull(stats);
    }

    @Test
    @DisplayName("相同数据的统计结果走缓存")
    void statsAreCached() {
        var first = stats.diseaseStats(pipeline.diseases());
        var second = stats.diseaseStats(pipeline.diseases());
        assertSame(first, second);
    }

    @Test
    @DisplayName("清空缓存后重新计算")
    void clearCacheForcesRecompute() {
        var first = stats.diseaseStats(pipeline.diseases());
        stats.clearCache();
        var afterEvict = stats.diseaseStats(pipeline.diseases());
        assertNotSame(first, afterEvict);
    }
}
