package cn.edu.neusoft.cs.datapipeline.crawl;

import org.jsoup.nodes.Element;

public final class CrawlUtils {

    private CrawlUtils() { /* utility class */ }

    public static String slug(String href) {
        int last = href.lastIndexOf('/');
        return last >= 0 && last < href.length() - 1 ? href.substring(last + 1) : href;
    }

    public static String extractName(Element a) {
        var h2 = a.select("h2").first();
        return h2 != null ? h2.text().trim() : a.text().trim();
    }

    public static String sectionText(Element section) {
        var p = section.selectFirst("p.leading-relaxed");
        if (p == null) {
            p = section.selectFirst("p");
        }
        return p != null ? p.text().trim() : "";
    }

    public static String extractTags(Element section) {
        var lis = section.select("li");
        if (lis.isEmpty()) {
            return "";
        }
        var sb = new StringBuilder();
        for (var li : lis) {
            if (!sb.isEmpty()) {
                sb.append("；");
            }
            sb.append(li.text().trim());
        }
        return sb.toString();
    }

    public static String parseField(Element section, String fieldName) {
        for (var div : section.select("div")) {
            var span = div.selectFirst("span.text-xs");
            if (span != null && fieldName.equals(span.text().trim())) {
                return extractTags(div);
            }
        }
        return "";
    }
}
