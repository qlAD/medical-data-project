package cn.edu.neusoft.cs.datapipeline.web;

import cn.edu.neusoft.cs.datapipeline.chart.ChartService;
import cn.edu.neusoft.cs.datapipeline.service.ExportService;
import cn.edu.neusoft.cs.datapipeline.service.PipelineService;
import cn.edu.neusoft.cs.datapipeline.service.TaskTracker;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@DisplayName("Controller Web 层测试")
class ControllerTest {

    private final PipelineService pipeline = mock(PipelineService.class);
    private final ChartService chart = mock(ChartService.class);
    private final ExportService export = mock(ExportService.class);
    private final TaskTracker tracker = mock(TaskTracker.class);

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        var controller = new Controller(pipeline, chart, export, tracker);
        mvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new ExceptionHandler())
                .build();
    }

    @Test
    @DisplayName("GET /health 返回各实体数量")
    void health() throws Exception {
        when(pipeline.diseases()).thenReturn(List.of());
        when(pipeline.drugs()).thenReturn(List.of());
        when(pipeline.hospitals()).thenReturn(List.of());

        mvc.perform(get("/api/pipeline/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.diseases").value(0))
                .andExpect(jsonPath("$.data.drugs").value(0))
                .andExpect(jsonPath("$.data.hospitals").value(0));
    }

    @Test
    @DisplayName("POST /crawl 返回 taskId")
    void startCrawl() throws Exception {
        when(pipeline.runAsync()).thenReturn("task-1");

        mvc.perform(post("/api/pipeline/crawl"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.taskId").value("task-1"))
                .andExpect(jsonPath("$.data.status").value("running"));
    }

    @Test
    @DisplayName("非法 entity → 400")
    void invalidEntity() throws Exception {
        mvc.perform(get("/api/pipeline/stats/foobar"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    @DisplayName("非法 chart index → 400")
    void invalidChartIndex() throws Exception {
        mvc.perform(get("/api/pipeline/chart/disease/9"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    @DisplayName("非法导出格式 → 400")
    void invalidExportFormat() throws Exception {
        mvc.perform(get("/api/pipeline/export/disease/pdf"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));
    }
}
