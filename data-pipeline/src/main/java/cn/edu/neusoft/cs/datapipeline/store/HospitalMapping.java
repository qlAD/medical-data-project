package cn.edu.neusoft.cs.datapipeline.store;

import cn.edu.neusoft.cs.datapipeline.model.Hospital;
import org.springframework.stereotype.Component;

import java.sql.Types;
import java.util.List;

@Component
public class HospitalMapping implements FieldMapping<Hospital> {

    @Override
    public Class<Hospital> entityClass() {
        return Hospital.class;
    }

    @Override
    public List<Column<Hospital, ?>> columns() {
        return List.of(
                FieldMapping.col("id", Hospital::id, Types.INTEGER, Long.class),
                FieldMapping.col("slug", Hospital::slug, Types.VARCHAR, String.class),
                FieldMapping.col("name", Hospital::name, Types.VARCHAR, String.class),
                FieldMapping.col("province_city", Hospital::provinceCity, Types.VARCHAR, String.class),
                FieldMapping.col("city_district", Hospital::cityDistrict, Types.VARCHAR, String.class),
                FieldMapping.col("address", Hospital::address, Types.VARCHAR, String.class),
                FieldMapping.col("phone", Hospital::phone, Types.VARCHAR, String.class),
                FieldMapping.col("website", Hospital::website, Types.VARCHAR, String.class),
                FieldMapping.col("postal_code", Hospital::postalCode, Types.VARCHAR, String.class),
                FieldMapping.col("level", Hospital::level, Types.VARCHAR, String.class),
                FieldMapping.col("hospital_type", Hospital::hospitalType, Types.VARCHAR, String.class),
                FieldMapping.col("key_depts", Hospital::keyDepartments, Types.VARCHAR, String.class),
                FieldMapping.col("data_source", Hospital::dataSource, Types.VARCHAR, String.class),
                FieldMapping.col("grade_a_flag", Hospital::gradeAFlag, Types.INTEGER, Integer.class),
                FieldMapping.col("general_flag", Hospital::generalFlag, Types.INTEGER, Integer.class),
                FieldMapping.col("has_key_dept", Hospital::hasKeyDeptFlag, Types.INTEGER, Integer.class),
                FieldMapping.col("emergency_flag", Hospital::emergencyFlag, Types.INTEGER, Integer.class),
                FieldMapping.col("surgery_flag", Hospital::surgeryFlag, Types.INTEGER, Integer.class),
                FieldMapping.col("teaching_flag", Hospital::teachingFlag, Types.INTEGER, Integer.class)
        );
    }
}
