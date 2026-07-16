package cn.edu.neusoft.cs.datapipeline.web;

import cn.edu.neusoft.cs.datapipeline.chart.ChartService;
import cn.edu.neusoft.cs.datapipeline.service.ExportService;
import cn.edu.neusoft.cs.datapipeline.service.PipelineService;
import cn.edu.neusoft.cs.datapipeline.service.TaskTracker;
import cn.edu.neusoft.cs.datapipeline.web.dto.ApiResponse;
import cn.edu.neusoft.cs.datapipeline.web.dto.StatsResponse;

import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api/pipeline")
public class Controller {
    private static final Set<String> ENTITIES = Set.of("disease", "drug", "hospital");
    private static final Set<String> FORMATS = Set.of("xlsx", "csv");

    private final PipelineService pipeline;
    private final ChartService chart;
    private final ExportService export;
    private final TaskTracker tracker;
    private volatile long lastCrawlAt = 0;
    private static final long CRAWL_COOLDOWN_MS = 60_000;

    public Controller(PipelineService pipeline, ChartService chart,
                      ExportService export, TaskTracker tracker) {
        this.pipeline = pipeline;
        this.chart = chart;
        this.export = export;
        this.tracker = tracker;
    }

    @PostMapping("/crawl")
    public ResponseEntity<ApiResponse<?>> startCrawl() {
        var now = System.currentTimeMillis();
        var elapsed = now - lastCrawlAt;
        if (elapsed < CRAWL_COOLDOWN_MS) {
            long waitSec = (CRAWL_COOLDOWN_MS - elapsed) / 1000;
            return ResponseEntity.status(429)
                    .body(ApiResponse.error("请等待 " + waitSec + " 秒后再启动爬取"));
        }
        lastCrawlAt = now;
        try {
            var taskId = pipeline.runAsync();
            return ResponseEntity.ok(ApiResponse.ok(Map.of("taskId", taskId, "status", "running")));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(409)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/crawl/{taskId}")
    public ApiResponse<Map<String, String>> crawlStatus(@PathVariable String taskId) {
        return ApiResponse.ok(Map.of("taskId", taskId, "status", tracker.status(taskId)));
    }

    @GetMapping("/stats/{entity}")
    public ApiResponse<?> getStats(@PathVariable String entity) {
        checkEntity(entity);
        return switch (entity) {
            case "disease" -> {
                var s = pipeline.stats().diseaseStats(pipeline.diseases());
                yield ApiResponse.ok(new StatsResponse(s.department(), s.subDepartment(),
                        s.symptom(), s.cureWay(), s.insurance(), s.curedProb(), s.analysis()));
            }
            case "drug" -> ApiResponse.ok(pipeline.stats().drugStats(pipeline.drugs()));
            case "hospital" -> ApiResponse.ok(pipeline.stats().hospitalStats(pipeline.hospitals()));
            default -> ApiResponse.error("Unknown entity");
        };
    }

    @GetMapping("/chart/{entity}/{index}")
    public ResponseEntity<byte[]> getChart(@PathVariable String entity, @PathVariable int index) {
        checkEntity(entity);
        checkIndex(index);
        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_PNG)
                .body(chart.png(entity, index));
    }

    @GetMapping("/export/{entity}/{format}")
    public ResponseEntity<Resource> export(@PathVariable String entity,
                                           @PathVariable String format) throws IOException {
        checkEntity(entity);
        if (!FORMATS.contains(format)) {
            throw new IllegalArgumentException("Format: xlsx or csv");
        }
        var file = switch (entity) {
            case "disease" -> export.exportDisease(pipeline.diseases(), format);
            case "drug" -> export.exportDrug(pipeline.drugs(), format);
            case "hospital" -> export.exportHospital(pipeline.hospitals(), format);
            default -> throw new IllegalArgumentException("Unknown entity");
        };
        var contentType = switch (format) {
            case "xlsx" -> "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
            case "csv" -> "text/csv; charset=UTF-8";
            default -> MediaType.APPLICATION_OCTET_STREAM_VALUE;
        };
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header("Content-Disposition", "attachment; filename=\"" + file.toFile().getName() + "\"")
                .body(new FileSystemResource(file));
    }

    @GetMapping("/health")
    public ApiResponse<Map<String, Object>> health() {
        return ApiResponse.ok(Map.of(
                "diseases", pipeline.diseases().size(),
                "drugs", pipeline.drugs().size(),
                "hospitals", pipeline.hospitals().size()));
    }

    private void checkEntity(String entity) {
        if (!ENTITIES.contains(entity)) {
            throw new IllegalArgumentException("Entity: disease/drug/hospital");
        }
    }

    private void checkIndex(int index) {
        if (index < 0 || index > 5) {
            throw new IllegalArgumentException("Chart index: 0-5");
        }
    }
}
