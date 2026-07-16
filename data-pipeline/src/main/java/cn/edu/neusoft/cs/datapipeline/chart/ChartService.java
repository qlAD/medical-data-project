package cn.edu.neusoft.cs.datapipeline.chart;

import cn.edu.neusoft.cs.datapipeline.service.PipelineService;
import cn.edu.neusoft.cs.datapipeline.service.StatsService;
import org.jfree.chart.ChartUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ChartService {
    private static final Logger log = LoggerFactory.getLogger(ChartService.class);

    private final PipelineService pipeline;
    private final StatsService statsService;
    private final Map<String, Map<Integer, byte[]>> cache = new ConcurrentHashMap<>();

    public ChartService(PipelineService pipeline, StatsService statsService) {
        this.pipeline = pipeline;
        this.statsService = statsService;
    }

    public byte[] png(String entity, int index) {
        if (index < 0 || index > 5) {
            throw new IllegalArgumentException("Chart index 0-5");
        }
        var entityCache = cache.computeIfAbsent(entity, k -> new ConcurrentHashMap<>());
        return entityCache.computeIfAbsent(index, i -> render(entity, i));
    }

    private byte[] render(String entity, int index) {
        var spec = ChartSpec.of(entity, index);
        var diseaseStats = statsService.diseaseStats(pipeline.diseases());
        var drugStats = statsService.drugStats(pipeline.drugs());
        var hospitalStats = statsService.hospitalStats(pipeline.hospitals());
        var chart = spec.build(statsService, diseaseStats, drugStats, hospitalStats);
        try (var out = new ByteArrayOutputStream()) {
            ChartUtils.writeChartAsPNG(out, chart,
                    cn.edu.neusoft.cs.datapipeline.support.Constants.CHART_PNG_WIDTH,
                    cn.edu.neusoft.cs.datapipeline.support.Constants.CHART_PNG_HEIGHT);
            return out.toByteArray();
        } catch (IOException e) {
            throw new RuntimeException("Chart render failed", e);
        }
    }

    public void invalidate() {
        cache.clear();
    }
}
