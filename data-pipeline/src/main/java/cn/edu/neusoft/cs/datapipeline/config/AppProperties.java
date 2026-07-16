package cn.edu.neusoft.cs.datapipeline.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.nio.file.Path;

@ConfigurationProperties("pipeline")
public record AppProperties(
        String baseUrl,
        String username,
        String password,
        Path outputDir,
        Crawl crawl,
        Executor executor
) {
    public record Crawl(int fetchTimeoutSec, int maxRetries,
                        int maxDetailRetries, int politeDelayMs) {
    }

    public record Executor(int poolSize) {
    }
}
