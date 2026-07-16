package cn.edu.neusoft.cs.datapipeline.model;

import cn.edu.neusoft.cs.datapipeline.inference.HospitalFlags;

public record Hospital(
        Long id,
        String slug,
        String name,
        String provinceCity,
        String cityDistrict,
        String address,
        String phone,
        String website,
        String postalCode,
        String level,
        String hospitalType,
        String keyDepartments,
        String dataSource,
        int gradeAFlag,
        int generalFlag,
        int hasKeyDeptFlag,
        int emergencyFlag,
        int surgeryFlag,
        int teachingFlag
) {
    public static Hospital raw(long id, String slug, String name,
                               String provinceCity, String cityDistrict, String address,
                               String phone, String website, String postalCode, String level,
                               String hospitalType, String keyDepartments, String dataSource) {
        return new Hospital(id, slug, name, provinceCity, cityDistrict, address,
                phone, website, postalCode, level, hospitalType, keyDepartments,
                dataSource, 0, 0, 0, 0, 0, 0);
    }

    public Hospital withFlags() {
        return new Hospital(id, slug, name, provinceCity, cityDistrict, address,
                phone, website, postalCode, level, hospitalType, keyDepartments,
                dataSource,
                HospitalFlags.gradeAFlag(level),
                HospitalFlags.generalFlag(hospitalType),
                HospitalFlags.hasKeyDeptFlag(keyDepartments),
                HospitalFlags.emergencyFlag(keyDepartments),
                HospitalFlags.surgeryFlag(keyDepartments),
                HospitalFlags.teachingFlag(name));
    }
}
