import {useCallback, useEffect, useState} from 'react'
import {useParams} from 'react-router-dom'
import {api} from '../api'
import {
    CHART_TITLES,
    ENTITY_LABELS,
    type DiseaseStats,
    type DrugStats,
    type EntityType,
    type HospitalStats
} from '../types'
import ChartCard from '../components/ChartCard'

type Stats = DiseaseStats | DrugStats | HospitalStats

export default function EntityPage() {
    const {entity} = useParams<{ entity: EntityType }>()
    const e = (entity ?? 'disease') as EntityType
    const [stats, setStats] = useState<Stats | null>(null)
    const [error, setError] = useState<string | null>(null)
    const [loading, setLoading] = useState(true)

    const load = useCallback(() => {
        setLoading(true)
        setError(null)
        api.stats(e).then(s => {
            setStats(s);
            setLoading(false)
        })
            .catch(err => {
                setError(err instanceof Error ? err.message : '加载失败');
                setLoading(false)
            })
    }, [e])

    useEffect(() => {
        load()
    }, [load])

    if (loading && !stats) return <div
        className="max-w-4xl mx-auto px-6 py-12 text-center text-academic-muted">加载中...</div>

    if (error && !stats) return (
        <div className="max-w-4xl mx-auto px-6 py-12 text-center">
            <p className="text-red-600 text-sm mb-4">{error}</p>
            <button onClick={load}
                    className="text-sm bg-academic-primary text-white px-4 py-2 hover:bg-academic-secondary transition-colors">重试
            </button>
        </div>
    )

    if (!stats) return null

    const analysis = 'analysis' in stats ? (stats as DiseaseStats).analysis : null

    return (
        <div className="max-w-4xl mx-auto px-6 py-12">
            <div className="mb-10 pb-6 border-b border-slate-200">
                <h1 className="text-2xl font-bold text-academic-primary">{ENTITY_LABELS[e]} 统计分析</h1>
                <p className="text-sm text-academic-light mt-1">6 个统计维度 · 6 种图表类型</p>
            </div>

            {analysis && (
                <div className="bg-white border border-slate-200 p-5 mb-8">
                    <h2 className="text-sm font-semibold text-academic-primary mb-3 tracking-wide uppercase">分析摘要</h2>
                    <ul className="space-y-1.5">
                        {analysis.map((a: string, i: number) => (
                            <li key={i} className="text-sm text-academic-gray leading-relaxed">· {a}</li>
                        ))}
                    </ul>
                </div>
            )}

            <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                {CHART_TITLES[e].map((title, i) => (
                    <ChartCard key={i} title={title} src={api.chartUrl(e, i)}/>
                ))}
            </div>
        </div>
    )
}
