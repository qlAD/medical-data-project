import {useState} from 'react'
import {ENTITY_LABELS, type EntityType, type ExportFormat} from '../types'
import {api} from '../api'

const entities: EntityType[] = ['disease', 'drug', 'hospital']
const formats: { key: ExportFormat; label: string }[] = [
    {key: 'xlsx', label: 'Excel (.xlsx)'},
    {key: 'csv', label: 'CSV (.csv)'},
]

export default function ExportPage() {
    const [downloading, setDownloading] = useState<string | null>(null)

    const handleDownload = (e: EntityType, f: ExportFormat) => {
        setDownloading(`${e}-${f}`)
        setTimeout(() => setDownloading(null), 2000)
    }

    return (
        <div className="max-w-4xl mx-auto px-6 py-12">
            <div className="mb-10 pb-6 border-b border-slate-200">
                <h1 className="text-2xl font-bold text-academic-primary">数据导出</h1>
                <p className="text-sm text-academic-light mt-1">下载原始数据用于离线分析</p>
            </div>

            <div className="bg-white border border-slate-200 overflow-hidden">
                <table className="w-full text-sm">
                    <thead className="bg-slate-50">
                    <tr>
                        <th className="text-left px-4 py-3 font-semibold text-academic-primary">数据集</th>
                        <th className="text-left px-4 py-3 font-semibold text-academic-primary">格式</th>
                        <th className="px-4 py-3"/>
                    </tr>
                    </thead>
                    <tbody>
                    {entities.map((e) =>
                        formats.map((f) => {
                            const key = `${e}-${f.key}`
                            const isDownloading = downloading === key
                            return (
                                <tr key={key}>
                                    <td className="px-4 py-3 text-academic-gray">{ENTITY_LABELS[e]}</td>
                                    <td className="px-4 py-3 text-academic-light">{f.label}</td>
                                    <td className="px-4 py-3 text-right">
                                        <a
                                            href={api.exportUrl(e, f.key)}
                                            onClick={() => handleDownload(e, f.key)}
                                            className={`font-medium transition-colors text-sm ${
                                                isDownloading
                                                    ? 'text-academic-muted cursor-wait'
                                                    : 'text-academic-secondary hover:text-academic-primary'
                                            }`}
                                        >
                                            {isDownloading ? '下载中...' : '下载'}
                                        </a>
                                    </td>
                                </tr>
                            )
                        }),
                    )}
                    </tbody>
                </table>
            </div>
        </div>
    )
}
