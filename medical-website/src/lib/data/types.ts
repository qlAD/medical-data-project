export interface Disease {
  name: string; slug: string; desc: string; cause: string; prevent: string;
  symptom: string[]; cureDepartment: string[]; cureWay: string[];
  cureLasttime: string; curedProb: string; costMoney: string;
  check: string[]; recommandDrug: string[]; acompany: string[];
  yibaoStatus: string; getProb: string; getWay: string;
  easyGet?: string;
  commonDrug?: string[];
  doEat?: string[];
  notEat?: string[];
  recommandEat?: string[];
}

export interface Drug {
  id: number;
  registrationName: string;
  brandName: string;
  manufacturer: string;
  approvalNumber: string;
  dosageForm: string;
  specification: string;
  insuranceLevel: string;
  insuranceCategory: string;
  employeeCopay: string;
  residentCopay: string;
  packUnit: string;
  packCount: string;
  doseUnit: string;
  drugCode: string;
  dataSource: string;
}

export interface DrugRow {
  id: number;
  registration_name: string;
  brand_name: string;
  manufacturer: string;
  approval_number: string;
  dosage_form: string;
  specification: string;
  insurance_level: string;
  insurance_category: string;
  employee_copay: string;
  resident_copay: string;
  pack_unit: string;
  pack_count: string;
  dose_unit: string;
  drug_code: string;
  data_source: string;
}

export interface DrugSearchEntry {
  id: number; name: string; manufacturer: string; insuranceLevel: string;
}

export interface Hospital {
  id: number;
  name: string;
  provinceCity: string;
  cityDistrict: string;
  address: string;
  phone: string;
  level: string;
  hospitalType: string;
  keyDepartments: string[];
  postalCode: string;
  website: string;
}

export interface HospitalRow {
  id: number;
  name: string;
  province_city: string;
  city_district: string;
  address: string;
  phone: string;
  level: string;
  hospital_type: string;
  key_departments: string | null;
  postal_code: string;
  website: string;
}

export interface HospitalSearchEntry {
  id: number; name: string; province: string; level: string; type: string;
}

export interface Subcategory {
  name: string; slug: string; diseaseCount: number;
  diseases: { name: string; slug: string }[];
}

export interface Category {
  name: string; slug: string; subcategories: Subcategory[];
}

export interface SearchEntry {
  name: string; slug: string; category: string; symptoms: string; desc: string;
}

export interface EntityCounts {
  diseases: number; drugs: number; hospitals: number; categories: number;
}
