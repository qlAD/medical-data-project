import {useEffect, useState} from 'react'
import {api} from '../api'
import type {HealthData} from '../types'
import StatCard from '../components/StatCard'
import CrawlButton from '../components/CrawlButton'

export default function Dashboard() {
    const [data, setData] = useState<HealthData | null>(null)
    const [error, setError] = useState<string | null>(null)
    const [loading, setLoading] = useState(true)

    const load = () => {
        setLoading(true)
        setError(null)
        api.health().then(d => {
            setData(d);
            setLoading(false)
        })
            .catch(err => {
                setError(err instanceof Error ? err.message : '加载失败');
                setLoading(false)
            })
    }
    useEffect(() => {
        load()
    }, [])

    return (
        <div className="max-w-4xl mx-auto px-6 py-12">
            <div className="mb-10 pb-6 border-b border-slate-200">
                <h1 className="text-2xl font-bold text-academic-primary">数据概览</h1>
                <p className="text-sm text-academic-light mt-1">
                    {loading ? '加载中...' : error ? '加载失败' : data ? `${data.diseases.toLocaleString()} 种疾病 · ${data.drugs.toLocaleString()} 种药品 · ${data.hospitals.toLocaleString()} 家医院` : ''}
                </p>
            </div>

            <div className="mb-8">
                <CrawlButton onComplete={load}/>
            </div>

            {error && (
                <div className="bg-red-50 border border-red-200 p-4 mb-8 text-center">
                    <p className="text-sm text-red-700 mb-3">{error}</p>
                    <button onClick={load}
                            className="text-sm bg-academic-primary text-white px-4 py-2 hover:bg-academic-secondary transition-colors">重试
                    </button>
                </div>
            )}

            <div className="grid grid-cols-3 gap-4 mb-8">
                <StatCard label="疾病数量" value={data?.diseases ?? 0}/>
                <StatCard label="药品数量" value={data?.drugs ?? 0}/>
                <StatCard label="医院数量" value={data?.hospitals ?? 0}/>
            </div>

            {(!loading && !error && data && data.diseases === 0 && data.drugs === 0 && data.hospitals === 0) && (
                <div className="bg-white border border-slate-200 p-6 text-center text-academic-gray text-sm">
                    暂无数据。请先点击「启动数据采集」按钮爬取数据。
                </div>
            )}
        </div>
    )
}
