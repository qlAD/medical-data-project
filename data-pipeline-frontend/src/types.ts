export interface ApiResponse<T> {
    success: boolean
    data: T
    error?: string
}

export interface HealthData {
    diseases: number
    drugs: number
    hospitals: number
}

export interface CrawlResult {
    taskId: string
    status: string
}

export interface DiseaseStats {
    department: Record<string, number>
    subDepartment: Record<string, number>
    symptom: Record<string, number>
    cureWay: Record<string, number>
    insurance: Record<string, number>
    curedProb: Record<string, number>
    analysis: string[]
    fatalByDept: Record<string, number>
    chronicByDept: Record<string, number>
    infectiousByIns: Record<string, number>
}

export interface DrugStats {
    insuranceLevel: Record<string, number>
    dosageForm: Record<string, number>
    chineseMedicine: Record<string, number>
    injection: Record<string, number>
    manufacturer: Record<string, number>
    insuranceCategory: Record<string, number>
    chineseMedByInsLevel: Record<string, number>
    injectionByInsLevel: Record<string, number>
}

export interface HospitalStats {
    level: Record<string, number>
    type: Record<string, number>
    province: Record<string, number>
    gradeA: Record<string, number>
    keyDept: Record<string, number>
    teaching: Record<string, number>
    gradeAByProvince: Record<string, number>
    teachingByLevel: Record<string, number>
}

export type EntityType = 'disease' | 'drug' | 'hospital'
export type ExportFormat = 'xlsx' | 'csv'

export const CHART_TITLES: Record<EntityType, string[]> = {
    disease: [
        '科室疾病数量分布', '子科室疾病数 Top15', '症状关键词频次 Top25',
        '治疗方式占比 Top12', '医保状态分布', '各科室致死疾病比例 Top15',
    ],
    drug: [
        '医保等级分布', '剂型分布 Top15', '中成药 vs 西药',
        '注射剂 vs 非注射剂', '各等级中成药占比', '医保目录药品 Top20',
    ],
    hospital: [
        '医院等级分布', '医院类型分布', '省市医院分布 Top15',
        '三甲 vs 非三甲', '各省三甲占比 Top15', '各等级教学医院率',
    ],
}

export const ENTITY_LABELS: Record<EntityType, string> = {
    disease: '疾病', drug: '药品', hospital: '医院',
}
