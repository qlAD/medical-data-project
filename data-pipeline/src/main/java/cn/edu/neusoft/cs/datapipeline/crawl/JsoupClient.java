package cn.edu.neusoft.cs.datapipeline.crawl;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class JsoupClient implements WebClient {
    private static final Logger log = LoggerFactory.getLogger(JsoupClient.class);

    private final List<String> userAgents;
    private final int timeoutMs;
    private final int maxRetries;
    private final int retryDelayMs;
    private String jwtCookie;

    public JsoupClient(List<String> userAgents, int timeoutSec, int maxRetries, int retryDelayMs) {
        this.userAgents = userAgents;
        this.timeoutMs = timeoutSec * 1000;
        this.maxRetries = maxRetries;
        this.retryDelayMs = retryDelayMs;
    }

    @Override
    public void setJwtCookie(String jwt) {
        this.jwtCookie = jwt;
    }

    @Override
    public Document fetch(String url) {
        for (int i = 0; i < maxRetries; i++) {
            try {
                var conn = Jsoup.connect(url)
                        .userAgent(randomUA())
                        .timeout(timeoutMs)
                        .ignoreContentType(true)
                        .ignoreHttpErrors(true)
                        .followRedirects(true);
                if (jwtCookie != null) {
                    conn.cookie("token", jwtCookie);
                }
                return conn.get();
            } catch (Exception e) {
                log.warn("Fetch failed (attempt {}): {} - {}", i + 1, url, e.getMessage());
                if (i == maxRetries - 1) {
                    throw new CrawlException("Failed to fetch: " + url, e);
                }
                try {
                    Thread.sleep(retryDelayMs);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    return null;
                }
            }
        }
        return null;
    }

    private String randomUA() {
        return userAgents.get(ThreadLocalRandom.current().nextInt(userAgents.size()));
    }
}
