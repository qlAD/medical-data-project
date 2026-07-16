package cn.edu.neusoft.cs.datapipeline.sanitize;

import cn.edu.neusoft.cs.datapipeline.support.Constants;

import java.util.regex.Pattern;

public final class HtmlSanitizer {
    private static final Pattern HTML = Pattern.compile("<[^>]+>", Pattern.DOTALL);

    private HtmlSanitizer() {
    }

    public static String clean(String s) {
        if (s == null || s.isBlank()) {
            return Constants.DEFAULT_VALUE;
        }
        return HTML.matcher(s).replaceAll("").trim();
    }
}
