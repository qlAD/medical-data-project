package cn.edu.neusoft.cs.datapipeline.crawl;

import cn.edu.neusoft.cs.datapipeline.model.Disease;
import cn.edu.neusoft.cs.datapipeline.sanitize.FieldParser;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.atomic.AtomicLong;

public class DiseaseCrawler extends Crawler<Disease> {
    private final AtomicLong idCounter = new AtomicLong(0);

    public DiseaseCrawler(WebClient client, ExecutorService executor,
                          int maxDetailRetries, int politeDelayMs, String baseUrl) {
        super(client, executor, maxDetailRetries, politeDelayMs, baseUrl);
    }

    @Override
    protected String entityName() {
        return "disease";
    }

    @Override
    protected List<Task> crawlListTasks() {
        var doc = client.fetch(baseUrl + "/diseases");
        if (doc == null) {
            return List.of();
        }
        var categories = new ArrayList<ListRef>();
        for (var catLink : doc.select("main a[href^=\"/diseases/\"]")) {
            var href = catLink.attr("href");
            if (href.indexOf('/', "/diseases/".length()) != -1) {
                continue;
            }
            categories.add(new ListRef(href, CrawlUtils.extractName(catLink)));
        }
        return discover(categories, this::crawlCategory);
    }

    private List<Task> crawlCategory(ListRef cat) {
        var tasks = new ArrayList<Task>();
        politeDelay();
        var catDoc = client.fetch(baseUrl + cat.href());
        if (catDoc == null) {
            return tasks;
        }
        for (var subLink : catDoc.select("main a[href^=\"/diseases/\"]")) {
            var subHref = subLink.attr("href");
            if (subHref.isEmpty()) {
                continue;
            }
            int s1 = "/diseases/".length();
            int s2 = subHref.indexOf('/', s1);
            int s3 = subHref.indexOf('/', s2 + 1);
            if (s2 == -1 || s3 != -1) {
                continue;
            }
            var subName = CrawlUtils.extractName(subLink);

            String pageUrl = baseUrl + subHref;
            while (pageUrl != null) {
                politeDelay();
                var listDoc = client.fetch(pageUrl);
                if (listDoc == null) {
                    break;
                }
                for (var a : listDoc.select("main a[href^=\"/diseases/detail/\"]")) {
                    tasks.add(new Task(a.attr("href"), cat.name(), subName));
                }
                pageUrl = findNextPage(listDoc, pageUrl);
            }
        }
        return tasks;
    }

    @Override
    protected Disease crawlDetail(Task task) {
        var doc = client.fetch(baseUrl + task.url());
        if (!isValid(doc)) {
            return null;
        }
        politeDelay();

        long id = idCounter.incrementAndGet();
        var h1 = doc.selectFirst("h1");
        String name = h1 != null ? h1.text().trim() : "";

        String cureTime = "", insurance = "", incidence = "", transmission = "";
        var curedProb = (java.math.BigDecimal) null;
        var costMoney = (java.math.BigDecimal) null;
        var metaGrid = doc.selectFirst("div.grid.grid-cols-2");
        if (metaGrid != null) {
            for (var div : metaGrid.select("div")) {
                var span = div.selectFirst("span.text-xs");
                var p = div.selectFirst("p.text-sm");
                if (span == null || p == null) {
                    continue;
                }
                var label = span.text().trim();
                var value = p.text().trim();
                switch (label) {
                    case "治疗周期" -> cureTime = value;
                    case "治愈概率" -> curedProb = FieldParser.parseCuredProb(value);
                    case "治疗费用" -> costMoney = FieldParser.parseMoney(value);
                    case "医保状态" -> insurance = value;
                    case "发病率" -> incidence = value;
                    case "传播方式" -> transmission = value;
                    default -> {
                    }
                }
            }
        }

        String desc = "", cause = "", prevent = "", symptom = "",
                cureDept = "", cureWay = "", check = "", drug = "", complication = "",
                easyGet = "", doEat = "", notEat = "", recommendEat = "";
        for (var section : doc.select("section")) {
            var h2 = section.selectFirst("h2.text-sm.font-semibold");
            if (h2 == null) {
                continue;
            }
            var title = h2.text().trim();
            switch (title) {
                case "疾病简介" -> desc = CrawlUtils.sectionText(section);
                case "典型症状" -> symptom = CrawlUtils.extractTags(section);
                case "病因" -> cause = CrawlUtils.sectionText(section);
                case "预防" -> prevent = CrawlUtils.sectionText(section);
                case "治疗信息" -> {
                    cureDept = CrawlUtils.parseField(section, "就诊科室");
                    cureWay = CrawlUtils.parseField(section, "治疗方式");
                    drug = CrawlUtils.parseField(section, "推荐药品");
                }
                case "检查项目" -> check = CrawlUtils.extractTags(section);
                case "并发症" -> complication = CrawlUtils.extractTags(section);
                case "易感人群" -> easyGet = CrawlUtils.sectionText(section);
                case "饮食建议" -> {
                    doEat = CrawlUtils.parseField(section, "宜吃");
                    notEat = CrawlUtils.parseField(section, "忌吃");
                    recommendEat = CrawlUtils.parseField(section, "推荐食谱");
                }
                default -> {
                }
            }
        }

        return Disease.raw(id, CrawlUtils.slug(task.url()), name, task.meta1(), task.meta2(),
                desc, cause, prevent, symptom, cureDept, cureWay, cureTime,
                curedProb, costMoney, check, drug, complication,
                insurance, incidence, transmission,
                easyGet, doEat, notEat, recommendEat, "");
    }
}
