package cn.edu.neusoft.cs.datapipeline.service;

import cn.edu.neusoft.cs.datapipeline.model.Disease;
import cn.edu.neusoft.cs.datapipeline.model.Drug;
import cn.edu.neusoft.cs.datapipeline.model.Hospital;
import cn.edu.neusoft.cs.datapipeline.store.CsvExport;
import cn.edu.neusoft.cs.datapipeline.store.DiseaseMapping;
import cn.edu.neusoft.cs.datapipeline.store.DrugMapping;
import cn.edu.neusoft.cs.datapipeline.store.ExcelExport;
import cn.edu.neusoft.cs.datapipeline.store.FieldMapping;
import cn.edu.neusoft.cs.datapipeline.store.HospitalMapping;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

public class ExportService {
    private final DiseaseMapping diseaseMapping;
    private final DrugMapping drugMapping;
    private final HospitalMapping hospitalMapping;
    private final Path outputDir;

    public ExportService(DiseaseMapping diseaseMapping, DrugMapping drugMapping,
                         HospitalMapping hospitalMapping, Path outputDir) {
        this.diseaseMapping = diseaseMapping;
        this.drugMapping = drugMapping;
        this.hospitalMapping = hospitalMapping;
        this.outputDir = outputDir;
        initDir();
    }

    private void initDir() {
        var dir = outputDir.toFile();
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    public Path exportDisease(List<Disease> data, String format) throws IOException {
        return export(data, diseaseMapping, "disease", format);
    }

    public Path exportDrug(List<Drug> data, String format) throws IOException {
        return export(data, drugMapping, "drug", format);
    }

    public Path exportHospital(List<Hospital> data, String format) throws IOException {
        return export(data, hospitalMapping, "hospital", format);
    }

    private <T> Path export(List<T> data, FieldMapping<T> mapping,
                            String entity, String format) throws IOException {
        return switch (format) {
            case "xlsx" -> {
                var bytes = ExcelExport.toXlsx(data, mapping, entity);
                var file = outputDir.resolve(entity + ".xlsx");
                java.nio.file.Files.write(file, bytes);
                yield file;
            }
            case "csv" -> {
                var file = outputDir.resolve(entity + ".csv");
                CsvExport.toFile(file, data, mapping);
                yield file;
            }
            default -> throw new IllegalArgumentException("Unsupported format: " + format + ". Use xlsx or csv.");
        };
    }
}
