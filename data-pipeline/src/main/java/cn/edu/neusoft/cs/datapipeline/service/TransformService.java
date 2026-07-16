package cn.edu.neusoft.cs.datapipeline.service;

import cn.edu.neusoft.cs.datapipeline.model.Disease;
import cn.edu.neusoft.cs.datapipeline.model.Drug;
import cn.edu.neusoft.cs.datapipeline.model.Hospital;
import cn.edu.neusoft.cs.datapipeline.store.Repository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public class TransformService {
    private static final Logger log = LoggerFactory.getLogger(TransformService.class);

    public List<Disease> transformDiseases(List<Disease> raw) {
        var cleaned = raw.stream()
                .map(Disease::withCleanedFields)
                .map(Disease::withFlags)
                .toList();
        log.info("Transformed {} diseases", cleaned.size());
        return cleaned;
    }

    public List<Drug> transformDrugs(List<Drug> raw) {
        var cleaned = raw.stream().map(Drug::withFlags).toList();
        log.info("Transformed {} drugs", cleaned.size());
        return cleaned;
    }

    public List<Hospital> transformHospitals(List<Hospital> raw) {
        var cleaned = raw.stream().map(Hospital::withFlags).toList();
        log.info("Transformed {} hospitals", cleaned.size());
        return cleaned;
    }
}
