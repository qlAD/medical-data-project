package cn.edu.neusoft.cs.datapipeline.crawl;

import cn.edu.neusoft.cs.datapipeline.model.Hospital;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.atomic.AtomicLong;

public class HospitalCrawler extends Crawler<Hospital> {
    private final AtomicLong idCounter = new AtomicLong(0);

    public HospitalCrawler(WebClient client, ExecutorService executor,
                           int maxDetailRetries, int politeDelayMs, String baseUrl) {
        super(client, executor, maxDetailRetries, politeDelayMs, baseUrl);
    }

    @Override
    protected String entityName() {
        return "hospital";
    }

    @Override
    protected List<Task> crawlListTasks() {
        var doc = client.fetch(baseUrl + "/hospitals");
        if (doc == null) {
            return List.of();
        }
        var provinces = new ArrayList<ListRef>();
        for (var provA : doc.select("main a[href^=\"/hospitals/\"]")) {
            var provHref = provA.attr("href");
            if (provHref.indexOf('/', "/hospitals/".length()) != -1) {
                continue;
            }
            provinces.add(new ListRef(provHref, CrawlUtils.extractName(provA)));
        }
        return discover(provinces, this::crawlProvince);
    }

    private List<Task> crawlProvince(ListRef prov) {
        var tasks = new ArrayList<Task>();
        politeDelay();
        var provDoc = client.fetch(baseUrl + prov.href());
        if (provDoc == null) {
            return tasks;
        }
        for (var distA : provDoc.select("main a[href^=\"/hospitals/\"]")) {
            var distHref = distA.attr("href");
            int s1 = "/hospitals/".length();
            int s2 = distHref.indexOf('/', s1);
            int s3 = distHref.indexOf('/', s2 + 1);
            if (s2 == -1 || s3 != -1) {
                continue;
            }
            var distName = CrawlUtils.extractName(distA);

            String pageUrl = baseUrl + distHref;
            while (pageUrl != null) {
                politeDelay();
                var listDoc = client.fetch(pageUrl);
                if (listDoc == null) {
                    break;
                }
                for (var a : listDoc.select("main a[href^=\"/hospitals/detail/\"]")) {
                    var nameEl = a.select("span.font-medium").first();
                    var n = nameEl != null ? nameEl.text().trim() : a.text().trim();
                    if (!n.isEmpty()) {
                        tasks.add(new Task(a.attr("href"), prov.name(), distName));
                    }
                }
                pageUrl = findNextPage(listDoc, pageUrl);
            }
        }
        return tasks;
    }

    @Override
    protected Hospital crawlDetail(Task task) {
        var doc = client.fetch(baseUrl + task.url());
        if (!isValid(doc)) {
            return null;
        }
        politeDelay();

        long id = idCounter.incrementAndGet();
        var h1 = doc.selectFirst("h1");
        String name = h1 != null ? h1.text().trim() : "";

        String level = "", hospitalType = "", address = "",
                phone = "", website = "", postalCode = "", keyDepts = "";

        var headerDiv = h1 != null ? h1.parent() : null;
        if (headerDiv != null) {
            for (var badge : headerDiv.select("span")) {
                var text = badge.text().trim();
                var cls = badge.className();
                if (text.isEmpty()) {
                    continue;
                }
                if (cls.contains("bg-red-50") || cls.contains("bg-amber-50")
                        || cls.contains("bg-blue-50") || cls.contains("bg-slate-50")
                        || cls.contains("bg-green-50")) {
                    level = text;
                } else if (cls.contains("bg-") || cls.contains("rounded")) {
                    hospitalType = text;
                } else if (text.contains("甲") || text.contains("乙") || text.contains("丙")
                        || text.contains("级") || text.contains("等")) {
                    if (level.isEmpty()) {
                        level = text;
                    }
                } else if (!text.isEmpty() && hospitalType.isEmpty()) {
                    hospitalType = text;
                }
            }
        }
        if (level.isEmpty()) {
            var allBadges = doc.select("span.text-xs");
            for (var badge : allBadges) {
                var text = badge.text().trim();
                if (text.contains("甲") || text.contains("乙") || text.contains("丙")
                        || text.contains("级")) {
                    level = text;
                    break;
                }
            }
        }

        var locDiv = doc.selectFirst("div.text-xs.text-academic-muted");
        if (locDiv != null) {
            var parts = locDiv.text().split("·");
            if (parts.length >= 2) {
            }
        }

        for (var section : doc.select("section")) {
            var h2 = section.selectFirst("h2.text-sm.font-semibold");
            if (h2 == null) {
                continue;
            }
            var title = h2.text().trim();
            if ("联系方式".equals(title)) {
                var grid = section.selectFirst("div.grid.grid-cols-2");
                if (grid == null) {
                    continue;
                }
                for (var div : grid.select("div")) {
                    var span = div.selectFirst("span.text-xs");
                    var p = div.selectFirst("p.text-sm");
                    if (span == null || p == null) {
                        continue;
                    }
                    switch (span.text().trim()) {
                        case "地址" -> address = p.text().trim();
                        case "电话" -> phone = p.text().trim();
                        case "网站" -> website = p.text().trim();
                        case "邮编" -> postalCode = p.text().trim();
                        default -> {
                        }
                    }
                }
            } else if ("重点科室".equals(title)) {
                keyDepts = CrawlUtils.extractTags(section);
            }
        }

        return Hospital.raw(id, CrawlUtils.slug(task.url()), name,
                task.meta1(), task.meta2(), address,
                phone, website, postalCode, level, hospitalType, keyDepts, "");
    }
}
