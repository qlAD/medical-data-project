package cn.edu.neusoft.cs.datapipeline.store;

import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

public final class ExcelExport {
    private ExcelExport() {
    }

    public static <T> byte[] toXlsx(List<T> data, FieldMapping<T> mapping, String sheetName) {
        try (var wb = new XSSFWorkbook()) {
            var sheet = wb.createSheet(sheetName);
            var columns = mapping.columns();

            var header = sheet.createRow(0);
            for (int i = 0; i < columns.size(); i++) {
                header.createCell(i).setCellValue(columns.get(i).name());
            }

            for (int r = 0; r < data.size(); r++) {
                var row = sheet.createRow(r + 1);
                var record = data.get(r);
                for (int c = 0; c < columns.size(); c++) {
                    var col = columns.get(c);
                    var val = col.getter().apply(record);
                    var cell = row.createCell(c);
                    switch (val) {
                        case null -> cell.setBlank();
                        case Number n -> cell.setCellValue(n.doubleValue());
                        default -> cell.setCellValue(val.toString());
                    }
                }
            }

            for (int i = 0; i < Math.min(5, columns.size()); i++) {
                sheet.autoSizeColumn(i);
            }

            var out = new ByteArrayOutputStream();
            wb.write(out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new RuntimeException("Excel export failed", e);
        }
    }
}
