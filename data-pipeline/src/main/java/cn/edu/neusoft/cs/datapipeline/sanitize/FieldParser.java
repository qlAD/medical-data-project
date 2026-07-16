package cn.edu.neusoft.cs.datapipeline.sanitize;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class FieldParser {
    private FieldParser() {
    }

    public static BigDecimal parseCuredProb(String raw) {
        if (raw == null) {
            return null;
        }
        var cleaned = raw.trim().replace("％", "%").replace("～", "-").replace("~", "-");
        if (cleaned.isEmpty()) {
            return null;
        }
        cleaned = cleaned.replace("%", "");
        if (cleaned.contains("-")) {
            var parts = cleaned.split("-");
            if (parts.length != 2) {
                return null;
            }
            var low = toDecimal(parts[0].trim());
            var high = toDecimal(parts[1].trim());
            if (low == null || high == null) {
                return null;
            }
            return low.add(high).divide(BigDecimal.valueOf(2), 2, RoundingMode.HALF_UP);
        }
        var r = toDecimal(cleaned);
        return r != null ? r.setScale(2, RoundingMode.HALF_UP) : null;
    }

    public static BigDecimal parseMoney(String raw) {
        if (raw == null) {
            return null;
        }
        var cleaned = raw.trim().replace(",", "").replace("，", "")
                .replaceAll("[元￥$\\s]", "");
        if (cleaned.isEmpty()) {
            return null;
        }
        if (cleaned.contains("-")) {
            var parts = cleaned.split("-");
            if (parts.length != 2) {
                return null;
            }
            var low = toDecimal(parts[0].trim());
            var high = toDecimal(parts[1].trim());
            if (low == null || high == null) {
                return null;
            }
            return low.add(high).divide(BigDecimal.valueOf(2), 2, RoundingMode.HALF_UP);
        }
        var r = toDecimal(cleaned);
        return r != null ? r.setScale(2, RoundingMode.HALF_UP) : null;
    }

    private static BigDecimal toDecimal(String s) {
        if (s == null || s.isEmpty()) {
            return null;
        }
        try {
            return new BigDecimal(s);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
