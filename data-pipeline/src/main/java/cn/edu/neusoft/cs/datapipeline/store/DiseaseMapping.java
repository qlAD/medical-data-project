package cn.edu.neusoft.cs.datapipeline.store;

import cn.edu.neusoft.cs.datapipeline.model.Disease;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.sql.Types;
import java.util.List;

@Component
public class DiseaseMapping implements FieldMapping<Disease> {

    @Override
    public Class<Disease> entityClass() {
        return Disease.class;
    }

    @Override
    public List<Column<Disease, ?>> columns() {
        return List.of(
                FieldMapping.col("id", Disease::id, Types.INTEGER, Long.class),
                FieldMapping.col("category_l1", Disease::categoryLevel1, Types.VARCHAR, String.class),
                FieldMapping.col("category_l2", Disease::categoryLevel2, Types.VARCHAR, String.class),
                FieldMapping.col("name", Disease::name, Types.VARCHAR, String.class),
                FieldMapping.col("slug", Disease::slug, Types.VARCHAR, String.class),
                FieldMapping.col("description", Disease::description, Types.VARCHAR, String.class),
                FieldMapping.col("cause", Disease::cause, Types.VARCHAR, String.class),
                FieldMapping.col("prevent", Disease::prevent, Types.VARCHAR, String.class),
                FieldMapping.col("symptom", Disease::symptom, Types.VARCHAR, String.class),
                FieldMapping.col("cure_department", Disease::cureDepartment, Types.VARCHAR, String.class),
                FieldMapping.col("cure_way", Disease::cureWay, Types.VARCHAR, String.class),
                FieldMapping.col("cure_last_time", Disease::cureLastTime, Types.VARCHAR, String.class),
                FieldMapping.col("cured_prob", Disease::curedProb, Types.NUMERIC, BigDecimal.class),
                FieldMapping.col("cost_money", Disease::costMoney, Types.NUMERIC, BigDecimal.class),
                FieldMapping.col("check_items", Disease::checkItems, Types.VARCHAR, String.class),
                FieldMapping.col("recommend_drug", Disease::recommendDrug, Types.VARCHAR, String.class),
                FieldMapping.col("complication", Disease::complication, Types.VARCHAR, String.class),
                FieldMapping.col("medical_insurance", Disease::medicalInsurance, Types.VARCHAR, String.class),
                FieldMapping.col("incidence", Disease::incidence, Types.VARCHAR, String.class),
                FieldMapping.col("transmission", Disease::transmissionRoute, Types.VARCHAR, String.class),
                FieldMapping.col("easy_get", Disease::easyGet, Types.VARCHAR, String.class),
                FieldMapping.col("do_eat", Disease::doEat, Types.VARCHAR, String.class),
                FieldMapping.col("not_eat", Disease::notEat, Types.VARCHAR, String.class),
                FieldMapping.col("recommend_eat", Disease::recommendEat, Types.VARCHAR, String.class),
                FieldMapping.col("data_source", Disease::dataSource, Types.VARCHAR, String.class),
                FieldMapping.col("fatal_flag", Disease::fatalFlag, Types.INTEGER, Integer.class),
                FieldMapping.col("smoking_flag", Disease::smokingFlag, Types.INTEGER, Integer.class),
                FieldMapping.col("drinking_flag", Disease::drinkingFlag, Types.INTEGER, Integer.class),
                FieldMapping.col("exercise_flag", Disease::exerciseFlag, Types.INTEGER, Integer.class),
                FieldMapping.col("infectious_flag", Disease::infectiousFlag, Types.INTEGER, Integer.class),
                FieldMapping.col("chronic_flag", Disease::chronicFlag, Types.INTEGER, Integer.class)
        );
    }
}
