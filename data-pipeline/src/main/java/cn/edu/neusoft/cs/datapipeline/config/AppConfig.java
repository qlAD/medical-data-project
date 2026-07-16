package cn.edu.neusoft.cs.datapipeline.config;

import cn.edu.neusoft.cs.datapipeline.chart.ChartService;
import cn.edu.neusoft.cs.datapipeline.crawl.*;
import cn.edu.neusoft.cs.datapipeline.model.Disease;
import cn.edu.neusoft.cs.datapipeline.model.Drug;
import cn.edu.neusoft.cs.datapipeline.model.Hospital;
import cn.edu.neusoft.cs.datapipeline.service.ExportService;
import cn.edu.neusoft.cs.datapipeline.service.PipelineService;
import cn.edu.neusoft.cs.datapipeline.service.StatsService;
import cn.edu.neusoft.cs.datapipeline.service.TaskTracker;
import cn.edu.neusoft.cs.datapipeline.store.*;

import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.AsyncConfigurer;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

@Configuration
@EnableAsync
@EnableCaching
public class AppConfig implements AsyncConfigurer {

    @Bean
    public CacheManager cacheManager() {
        return new ConcurrentMapCacheManager("stats");
    }

    @Bean
    public StatsService statsService() {
        return new StatsService();
    }

    @Bean("appExecutor")
    @Override
    public Executor getAsyncExecutor() {
        var e = new ThreadPoolTaskExecutor();
        e.setCorePoolSize(2);
        e.setMaxPoolSize(4);
        e.setQueueCapacity(10);
        e.setThreadNamePrefix("pipeline-");
        e.initialize();
        return e;
    }

    @Bean
    public java.util.concurrent.ExecutorService crawlThreadPool(AppProperties props) {
        var counter = new java.util.concurrent.atomic.AtomicInteger();
        return Executors.newFixedThreadPool(props.executor().poolSize(),
                r -> {
                    var t = new Thread(r, "crawl-" + counter.incrementAndGet());
                    t.setDaemon(true);
                    return t;
                });
    }

    @Bean
    public WebClient webClient(AppProperties props) {
        return new JsoupClient(defaultUserAgents(),
                props.crawl().fetchTimeoutSec(), props.crawl().maxRetries(),
                props.crawl().politeDelayMs());
    }

    @Bean
    public AuthHandler authHandler(AppProperties props) {
        return new HttpAuth(props.baseUrl());
    }

    @Bean
    public DiseaseCrawler diseaseCrawler(WebClient client, java.util.concurrent.ExecutorService crawlThreadPool, AppProperties props) {
        return new DiseaseCrawler(client, crawlThreadPool,
                props.crawl().maxDetailRetries(), props.crawl().politeDelayMs(), props.baseUrl());
    }

    @Bean
    public DrugCrawler drugCrawler(WebClient client, java.util.concurrent.ExecutorService crawlThreadPool, AppProperties props) {
        return new DrugCrawler(client, crawlThreadPool,
                props.crawl().maxDetailRetries(), props.crawl().politeDelayMs(), props.baseUrl());
    }

    @Bean
    public HospitalCrawler hospitalCrawler(WebClient client, java.util.concurrent.ExecutorService crawlThreadPool, AppProperties props) {
        return new HospitalCrawler(client, crawlThreadPool,
                props.crawl().maxDetailRetries(), props.crawl().politeDelayMs(), props.baseUrl());
    }

    @Bean
    public SqliteRepository<Disease> diseaseRepo(AppProperties props, DiseaseMapping mapping) {
        return new SqliteRepository<>(
                props.outputDir().resolve("disease.db").toFile(), "disease", mapping);
    }

    @Bean
    public SqliteRepository<Drug> drugRepo(AppProperties props, DrugMapping mapping) {
        return new SqliteRepository<>(
                props.outputDir().resolve("drug.db").toFile(), "drug", mapping);
    }

    @Bean
    public SqliteRepository<Hospital> hospitalRepo(AppProperties props, HospitalMapping mapping) {
        return new SqliteRepository<>(
                props.outputDir().resolve("hospital.db").toFile(), "hospital", mapping);
    }

    @Bean
    public PipelineService pipelineService(DiseaseCrawler dc, DrugCrawler drc, HospitalCrawler hc,
                                           SqliteRepository<Disease> dRepo, SqliteRepository<Drug> drRepo,
                                           SqliteRepository<Hospital> hRepo, TaskTracker tracker,
                                           AuthHandler authHandler, WebClient webClient,
                                           StatsService statsService,
                                           @org.springframework.context.annotation.Lazy ChartService chartService,
                                           AppProperties props) {
        return new PipelineService(dc, drc, hc, dRepo, drRepo, hRepo, tracker,
                authHandler, webClient, statsService, chartService,
                props.username(), props.password());
    }

    @Bean
    public ChartService chartService(PipelineService pipeline, StatsService statsService) {
        return new ChartService(pipeline, statsService);
    }

    @Bean
    public ExportService exportService(DiseaseMapping dm, DrugMapping drm, HospitalMapping hm,
                                       AppProperties props) {
        return new ExportService(dm, drm, hm, props.outputDir());
    }

    private static List<String> defaultUserAgents() {
        return List.of(
                "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/148.0.0.0 Safari/537.36",
                "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/148.0.0.0 Safari/537.36",
                "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/148.0.0.0 Safari/537.36",
                "Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:133.0) Gecko/20100101 Firefox/133.0",
                "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.0.0 Safari/537.36"
        );
    }
}
