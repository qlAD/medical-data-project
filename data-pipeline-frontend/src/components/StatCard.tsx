export default function StatCard({label, value}: { label: string; value: number }) {
    return (
        <div className="bg-white border border-slate-200 p-5 text-center">
            <div className="text-3xl font-bold text-academic-primary">{value.toLocaleString()}</div>
            <div className="text-xs text-academic-muted mt-1">{label}</div>
        </div>
    )
}
