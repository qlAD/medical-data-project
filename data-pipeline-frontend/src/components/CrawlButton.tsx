import {useEffect, useRef, useState} from 'react'
import {api} from '../api'

const POLL_INTERVAL = 2000

export default function CrawlButton({onComplete}: { onComplete?: () => void }) {
    const [taskId, setTaskId] = useState<string | null>(null)
    const [status, setStatus] = useState<string | null>(null)
    const [loading, setLoading] = useState(false)
    const [errorMsg, setErrorMsg] = useState<string | null>(null)
    const timerRef = useRef<ReturnType<typeof setInterval> | null>(null)
    const failCount = useRef(0)

    useEffect(() => {
        return () => {
            if (timerRef.current) clearInterval(timerRef.current)
        }
    }, [])

    const start = async () => {
        setLoading(true)
        setErrorMsg(null)
        try {
            const r = await api.startCrawl()
            setTaskId(r.taskId)
            setStatus(r.status)
            poll(r.taskId)
        } catch (e) {
            setStatus('failed')
            setErrorMsg(e instanceof Error ? e.message : '启动失败')
            setLoading(false)
        }
    }

    const poll = async (id: string) => {
        failCount.current = 0
        timerRef.current = setInterval(async () => {
            try {
                const r = await api.crawlStatus(id)
                failCount.current = 0
                setStatus(r.status)
                if (r.status !== 'running') {
                    clearInterval(timerRef.current!)
                    timerRef.current = null
                    setLoading(false)
                    onComplete?.()
                }
            } catch {
                failCount.current++
                if (failCount.current >= 5) {
                    setStatus('failed')
                    setErrorMsg('轮询超时，请查看后端日志确认状态')
                    clearInterval(timerRef.current!)
                    timerRef.current = null
                    setLoading(false)
                }
            }
        }, POLL_INTERVAL)
    }

    return (
        <div className="flex items-center gap-4">
            <button
                onClick={start}
                disabled={loading}
                className="text-sm bg-academic-primary text-white px-4 py-2 font-medium hover:bg-academic-secondary disabled:opacity-50 disabled:cursor-not-allowed transition-colors"
            >
                {loading ? '采集中...' : '启动数据采集'}
            </button>
            {status && (
                <span className={`text-xs px-2 py-0.5 border ${
                    status === 'completed'
                        ? 'text-emerald-800 bg-emerald-50 border-emerald-200'
                        : status === 'failed' || status.startsWith('failed:')
                            ? 'text-red-800 bg-red-50 border-red-200'
                            : 'text-amber-800 bg-amber-50 border-amber-200'
                }`}>
          {status === 'completed' ? '已完成'
              : status === 'failed' || status.startsWith('failed:') ? '失败'
                  : '运行中'}
        </span>
            )}
            {taskId && <span className="text-xs text-academic-muted">ID: {taskId}</span>}
            {errorMsg && <span className="text-xs text-red-600">{errorMsg}</span>}
        </div>
    )
}
