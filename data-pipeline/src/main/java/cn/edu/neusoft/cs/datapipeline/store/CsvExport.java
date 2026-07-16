package cn.edu.neusoft.cs.datapipeline.store;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class CsvExport {
    private CsvExport() {
    }

    public static <T> void toFile(Path path, List<T> data, FieldMapping<T> mapping) throws IOException {
        var sb = new StringBuilder();
        sb.append('﻿');

        var columns = mapping.columns();

        for (int i = 0; i < columns.size(); i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(csv(columns.get(i).name()));
        }
        sb.append('\n');

        for (var record : data) {
            for (int i = 0; i < columns.size(); i++) {
                if (i > 0) {
                    sb.append(',');
                }
                var val = columns.get(i).getter().apply(record);
                sb.append(csv(val != null ? val.toString() : ""));
            }
            sb.append('\n');
        }

        Files.writeString(path, sb.toString(), StandardCharsets.UTF_8);
    }

    private static String csv(String s) {
        if (s == null || s.isEmpty()) {
            return "";
        }
        if (s.contains(",") || s.contains("\"") || s.contains("\n")) {
            return "\"" + s.replace("\"", "\"\"") + "\"";
        }
        return s;
    }
}
