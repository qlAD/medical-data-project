package cn.edu.neusoft.cs.datapipeline.crawl;

import cn.edu.neusoft.cs.datapipeline.model.Drug;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.atomic.AtomicLong;

public class DrugCrawler extends Crawler<Drug> {
    private final AtomicLong idCounter = new AtomicLong(0);

    public DrugCrawler(WebClient client, ExecutorService executor,
                       int maxDetailRetries, int politeDelayMs, String baseUrl) {
        super(client, executor, maxDetailRetries, politeDelayMs, baseUrl);
    }

    @Override
    protected String entityName() {
        return "drug";
    }

    @Override
    protected List<Task> crawlListTasks() {
        var levels = new ArrayList<ListRef>();
        for (var insurance : new String[]{"甲", "乙", "丙"}) {
            levels.add(new ListRef("/drugs/" + insurance, insurance));
        }
        return discover(levels, this::crawlLevel);
    }

    private List<Task> crawlLevel(ListRef level) {
        var tasks = new ArrayList<Task>();
        String pageUrl = baseUrl + level.href();
        while (pageUrl != null) {
            politeDelay();
            var doc = client.fetch(pageUrl);
            if (doc == null) {
                break;
            }
            for (var row : doc.select("table tbody tr")) {
                var cells = row.select("td");
                if (cells.size() >= 4) {
                    var link = cells.get(0).selectFirst("a[href^=\"/drugs/detail/\"]");
                    if (link != null) {
                        tasks.add(new Task(link.attr("href"), level.name(), ""));
                    }
                }
            }
            pageUrl = findNextPage(doc, pageUrl);
        }
        return tasks;
    }

    @Override
    protected Drug crawlDetail(Task task) {
        var doc = client.fetch(baseUrl + task.url());
        if (!isValid(doc)) {
            return null;
        }
        politeDelay();

        long id = idCounter.incrementAndGet();
        var h1 = doc.selectFirst("h1");
        String regName = h1 != null ? h1.text().trim() : "";

        String brandName = "", manufacturer = "", approvalNo = "",
                dosageForm = "", specification = "", packUnit = "",
                packCount = "", doseUnit = "", insuranceLevel = task.meta1(),
                insuranceCategory = "", employeeCopay = "", residentCopay = "";

        for (var section : doc.select("section")) {
            var h2 = section.selectFirst("h2.text-sm.font-semibold");
            if (h2 == null) {
                continue;
            }
            var title = h2.text().trim();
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
                var label = span.text().trim();
                var value = p.text().trim();
                switch (title) {
                    case "基本信息" -> {
                        switch (label) {
                            case "药品名称" -> regName = value;
                            case "商品名称" -> brandName = value;
                            case "生产企业" -> manufacturer = value;
                            case "批准文号" -> approvalNo = value;
                            default -> {
                            }
                        }
                    }
                    case "规格信息" -> {
                        switch (label) {
                            case "注册剂型" -> dosageForm = value;
                            case "注册规格" -> specification = value;
                            case "包装单位" -> packUnit = value;
                            case "包装数量" -> packCount = value;
                            case "最小剂量单位" -> doseUnit = value;
                            default -> {
                            }
                        }
                    }
                    case "医保信息" -> {
                        switch (label) {
                            case "医保等级" -> insuranceLevel = value.replace("类", "");
                            case "医保目录" -> insuranceCategory = value;
                            case "职工首付比例" -> employeeCopay = value;
                            case "居民首付比例" -> residentCopay = value;
                            default -> {
                            }
                        }
                    }
                    default -> {
                    }
                }
            }
        }

        return Drug.raw(id, CrawlUtils.slug(task.url()), regName, brandName,
                manufacturer, approvalNo, dosageForm, specification, insuranceLevel,
                insuranceCategory, employeeCopay, residentCopay, packUnit, packCount,
                doseUnit, "", "");
    }
}
