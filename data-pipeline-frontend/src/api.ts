import type {
    ApiResponse,
    CrawlResult,
    DiseaseStats,
    DrugStats,
    EntityType,
    ExportFormat,
    HealthData,
    HospitalStats
} from './types'

const BASE = '/api/pipeline'

async function get<T>(url: string): Promise<T> {
    const res = await fetch(BASE + url)
    if (!res.ok) throw new Error(`${res.status}: ${res.statusText}`)
    const json: ApiResponse<T> = await res.json()
    if (!json.success) throw new Error(json.error ?? 'Unknown error')
    return json.data
}

async function post<T>(url: string): Promise<T> {
    const res = await fetch(BASE + url, {method: 'POST'})
    if (!res.ok) throw new Error(`${res.status}: ${res.statusText}`)
    const json: ApiResponse<T> = await res.json()
    if (!json.success) throw new Error(json.error ?? 'Unknown error')
    return json.data
}

export const api = {
    health: () => get<HealthData>('/health'),

    startCrawl: () => post<CrawlResult>('/crawl'),

    crawlStatus: (taskId: string) => get<CrawlResult>(`/crawl/${taskId}`),

    stats: (entity: EntityType) => {
        type StatsMap = { disease: DiseaseStats; drug: DrugStats; hospital: HospitalStats }
        return get<StatsMap[typeof entity]>(`/stats/${entity}`)
    },

    chartUrl: (entity: EntityType, index: number) => `${BASE}/chart/${entity}/${index}`,

    exportUrl: (entity: EntityType, format: ExportFormat) =>
        `${BASE}/export/${entity}/${format}`,
}
