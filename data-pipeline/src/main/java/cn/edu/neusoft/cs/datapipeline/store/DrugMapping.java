package cn.edu.neusoft.cs.datapipeline.store;

import cn.edu.neusoft.cs.datapipeline.model.Drug;
import org.springframework.stereotype.Component;

import java.sql.Types;
import java.util.List;

@Component
public class DrugMapping implements FieldMapping<Drug> {

    @Override
    public Class<Drug> entityClass() {
        return Drug.class;
    }

    @Override
    public List<Column<Drug, ?>> columns() {
        return List.of(
                FieldMapping.col("id", Drug::id, Types.INTEGER, Long.class),
                FieldMapping.col("slug", Drug::slug, Types.VARCHAR, String.class),
                FieldMapping.col("registration_name", Drug::registrationName, Types.VARCHAR, String.class),
                FieldMapping.col("brand_name", Drug::brandName, Types.VARCHAR, String.class),
                FieldMapping.col("manufacturer", Drug::manufacturer, Types.VARCHAR, String.class),
                FieldMapping.col("approval_number", Drug::approvalNumber, Types.VARCHAR, String.class),
                FieldMapping.col("dosage_form", Drug::dosageForm, Types.VARCHAR, String.class),
                FieldMapping.col("specification", Drug::specification, Types.VARCHAR, String.class),
                FieldMapping.col("insurance_level", Drug::insuranceLevel, Types.VARCHAR, String.class),
                FieldMapping.col("insurance_category", Drug::insuranceCategory, Types.VARCHAR, String.class),
                FieldMapping.col("employee_copay", Drug::employeeCopay, Types.VARCHAR, String.class),
                FieldMapping.col("resident_copay", Drug::residentCopay, Types.VARCHAR, String.class),
                FieldMapping.col("pack_unit", Drug::packUnit, Types.VARCHAR, String.class),
                FieldMapping.col("pack_count", Drug::packCount, Types.VARCHAR, String.class),
                FieldMapping.col("dose_unit", Drug::doseUnit, Types.VARCHAR, String.class),
                FieldMapping.col("drug_code", Drug::drugCode, Types.VARCHAR, String.class),
                FieldMapping.col("data_source", Drug::dataSource, Types.VARCHAR, String.class),
                FieldMapping.col("insurance_flag", Drug::insuranceFlag, Types.INTEGER, Integer.class),
                FieldMapping.col("class_a_flag", Drug::classAFlag, Types.INTEGER, Integer.class),
                FieldMapping.col("chinese_med_flag", Drug::chineseMedicineFlag, Types.INTEGER, Integer.class),
                FieldMapping.col("injection_flag", Drug::injectionFlag, Types.INTEGER, Integer.class),
                FieldMapping.col("class_c_flag", Drug::classCFlag, Types.INTEGER, Integer.class),
                FieldMapping.col("branded_flag", Drug::brandedFlag, Types.INTEGER, Integer.class)
        );
    }
}
