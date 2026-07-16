package cn.edu.neusoft.cs.datapipeline.service;

import cn.edu.neusoft.cs.datapipeline.chart.ChartService;
import cn.edu.neusoft.cs.datapipeline.crawl.*;
import cn.edu.neusoft.cs.datapipeline.model.Disease;
import cn.edu.neusoft.cs.datapipeline.model.Drug;
import cn.edu.neusoft.cs.datapipeline.model.Hospital;
import cn.edu.neusoft.cs.datapipeline.store.Repository;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public class PipelineService {
    private static final Logger log = LoggerFactory.getLogger(PipelineService.class);

    private final DiseaseCrawler diseaseCrawler;
    private final DrugCrawler drugCrawler;
    private final HospitalCrawler hospitalCrawler;
    private final TransformService transformService = new TransformService();
    private final StatsService statsService;
    private final ChartService chartService;
    private final Repository<Disease> diseaseRepo;
    private final Repository<Drug> drugRepo;
    private final Repository<Hospital> hospitalRepo;
    private final TaskTracker tracker;
    private final AuthHandler authHandler;
    private final WebClient webClient;
    private final String username;
    private final String password;

    private final java.util.concurrent.atomic.AtomicBoolean running =
            new java.util.concurrent.atomic.AtomicBoolean(false);

    private volatile List<Disease> diseaseCache = List.of();
    private volatile List<Drug> drugCache = List.of();
    private volatile List<Hospital> hospitalCache = List.of();

    public PipelineService(DiseaseCrawler diseaseCrawler, DrugCrawler drugCrawler,
                           HospitalCrawler hospitalCrawler,
                           Repository<Disease> diseaseRepo, Repository<Drug> drugRepo,
                           Repository<Hospital> hospitalRepo, TaskTracker tracker,
                           AuthHandler authHandler, WebClient webClient,
                           StatsService statsService, ChartService chartService,
                           String username, String password) {
        this.diseaseCrawler = diseaseCrawler;
        this.drugCrawler = drugCrawler;
        this.hospitalCrawler = hospitalCrawler;
        this.diseaseRepo = diseaseRepo;
        this.drugRepo = drugRepo;
        this.hospitalRepo = hospitalRepo;
        this.tracker = tracker;
        this.authHandler = authHandler;
        this.webClient = webClient;
        this.statsService = statsService;
        this.chartService = chartService;
        this.username = username;
        this.password = password;
    }

    @PostConstruct
    void loadFromDb() {
        diseaseCache = diseaseRepo.findAll();
        drugCache = drugRepo.findAll();
        hospitalCache = hospitalRepo.findAll();
        if (!diseaseCache.isEmpty()) {
            log.info("Loaded existing data: {} diseases, {} drugs, {} hospitals",
                    diseaseCache.size(), drugCache.size(), hospitalCache.size());
        }
    }

    public String runAsync() {
        if (!running.compareAndSet(false, true)) {
            throw new IllegalStateException("A crawl is already running");
        }
        var taskId = tracker.create();
        Thread.ofVirtual().start(() -> {
            try {
                tracker.update(taskId, "authenticating");
                authenticate();

                tracker.update(taskId, "crawling");
                var diseases = diseaseCrawler.crawl();
                var drugs = drugCrawler.crawl();
                var hospitals = hospitalCrawler.crawl();

                tracker.update(taskId, "transforming");
                diseaseCache = transformService.transformDiseases(diseases);
                drugCache = transformService.transformDrugs(drugs);
                hospitalCache = transformService.transformHospitals(hospitals);

                tracker.update(taskId, "storing");
                diseaseRepo.deleteAll();
                diseaseRepo.insertAll(diseaseCache);
                drugRepo.deleteAll();
                drugRepo.insertAll(drugCache);
                hospitalRepo.deleteAll();
                hospitalRepo.insertAll(hospitalCache);

                statsService.clearCache();
                chartService.invalidate();

                tracker.update(taskId, "completed");
                log.info("Pipeline complete: {} diseases, {} drugs, {} hospitals",
                        diseaseCache.size(), drugCache.size(), hospitalCache.size());
            } catch (Exception e) {
                log.error("Pipeline failed", e);
                tracker.update(taskId, "failed: " + e.getMessage());
            } finally {
                running.set(false);
            }
        });
        return taskId;
    }

    private void authenticate() {
        if (username == null || username.isBlank()
                || password == null || password.isBlank()) {
            log.info("No crawler credentials (PIPELINE_USERNAME/PIPELINE_PASSWORD); "
                    + "crawling without authentication");
            return;
        }
        var token = authHandler.login(username, password);
        if (token != null && !token.isBlank()) {
            webClient.setJwtCookie(token);
            log.info("Crawler authenticated as '{}'", username);
        } else {
            log.warn("Crawler authentication failed for '{}'; "
                    + "continuing unauthenticated", username);
        }
    }

    public List<Disease> diseases() {
        return diseaseCache;
    }

    public List<Drug> drugs() {
        return drugCache;
    }

    public List<Hospital> hospitals() {
        return hospitalCache;
    }

    public StatsService stats() {
        return statsService;
    }
}
