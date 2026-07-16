package cn.edu.neusoft.cs.datapipeline.crawl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;

public abstract class Crawler<T> {
    protected final Logger log = LoggerFactory.getLogger(getClass());
    protected final WebClient client;
    protected final String baseUrl;
    private final ExecutorService executor;
    private final int maxDetailRetries;
    private final int politeDelayMs;

    public record Task(String url, String meta1, String meta2) {
    }

    protected record ListRef(String href, String name) {
    }

    protected List<Task> discover(List<ListRef> refs, Function<ListRef, List<Task>> perRef) {
        var futures = new ArrayList<Future<List<Task>>>();
        for (var ref : refs) {
            futures.add(executor.submit(() -> perRef.apply(ref)));
        }
        var all = new ArrayList<Task>();
        for (var f : futures) {
            try {
                all.addAll(f.get());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            } catch (ExecutionException e) {
                var cause = e.getCause() != null ? e.getCause().getMessage() : e.getMessage();
                log.warn("List discovery branch failed: {}", cause);
            }
        }
        return all;
    }

    protected Crawler(WebClient client, ExecutorService executor,
                      int maxDetailRetries, int politeDelayMs, String baseUrl) {
        this.client = client;
        this.executor = executor;
        this.maxDetailRetries = maxDetailRetries;
        this.politeDelayMs = politeDelayMs;
        this.baseUrl = baseUrl;
    }

    public List<T> crawl() {
        var tasks = crawlListTasks();
        int total = tasks.size();
        log.info("Found {} detail URLs for {}", total, entityName());
        var results = new ConcurrentLinkedQueue<T>();
        var done = new AtomicInteger(0);
        var futures = new ArrayList<Future<?>>();
        for (var task : tasks) {
            futures.add(executor.submit(() -> {
                for (int i = 0; i < maxDetailRetries; i++) {
                    var entity = crawlDetail(task);
                    if (entity != null) {
                        results.add(entity);
                        int n = done.incrementAndGet();
                        if (n % 10 == 0 || n == total) {
                            log.info("{} progress: {}/{}", entityName(), n, total);
                        }
                        return;
                    }
                }
                done.incrementAndGet();
                log.warn("Failed to crawl detail after {} retries: {}", maxDetailRetries, task.url());
            }));
        }
        for (var f : futures) {
            try {
                f.get();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            } catch (ExecutionException e) {
                log.warn("Detail task error: {}", e.getCause() != null ? e.getCause().getMessage() : e.getMessage());
            }
        }
        var list = new ArrayList<>(results);
        log.info("{} crawl complete: {} records", entityName(), list.size());
        return list;
    }

    protected abstract String entityName();

    protected abstract List<Task> crawlListTasks();

    protected abstract T crawlDetail(Task task);

    protected void politeDelay() {
        if (politeDelayMs > 0) {
            try {
                Thread.sleep(politeDelayMs);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    protected boolean isValid(org.jsoup.nodes.Document doc) {
        if (doc == null) {
            return false;
        }
        var title = doc.title();
        return title != null && !title.contains("验证") && !title.contains("captcha");
    }

    protected String findNextPage(org.jsoup.nodes.Document doc, String currentUrl) {
        for (var a : doc.select("nav a[href]")) {
            if ("下一页".equals(a.text().trim())) {
                var href = a.attr("href");
                if (href.startsWith("/")) {
                    return baseUrl + href;
                }
                if (href.startsWith("?")) {
                    var base = currentUrl.contains("?")
                            ? currentUrl.substring(0, currentUrl.indexOf("?"))
                            : currentUrl;
                    return base + href;
                }
            }
        }
        return null;
    }
}
