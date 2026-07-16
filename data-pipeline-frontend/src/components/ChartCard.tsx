import {useState} from 'react'

export default function ChartCard({title, src}: { title: string; src: string }) {
    const [failed, setFailed] = useState(false)

    return (
        <div className="bg-white border border-slate-200 overflow-hidden">
            <div className="px-4 py-2 border-b border-slate-100 bg-slate-50">
                <span className="text-xs font-semibold text-academic-primary tracking-wide uppercase">{title}</span>
            </div>
            {failed ? (
                <div className="w-full h-48 flex items-center justify-center bg-slate-50">
                    <span className="text-sm text-academic-muted">图表加载失败</span>
                </div>
            ) : (
                <img
                    src={src}
                    alt={title}
                    className="w-full h-auto"
                    loading="lazy"
                    onError={() => setFailed(true)}
                />
            )}
        </div>
    )
}
