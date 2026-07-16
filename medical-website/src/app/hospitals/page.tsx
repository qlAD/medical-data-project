import { getProvinces, getHospitalCount } from "@/lib/data";
import Link from "next/link";

export default async function HospitalsPage() {
  const provinces = getProvinces();
  const totalHospitals = getHospitalCount();

  return (
    <div className="max-w-4xl mx-auto px-6 py-12">
      <nav className="text-xs text-academic-muted mb-8 flex items-center">
        <Link href="/" className="hover:text-academic-secondary">首页</Link>
        <span className="mx-2 text-academic-muted">/</span>
        <span className="text-academic-gray">医院</span>
      </nav>

      <div className="mb-10 pb-6 border-b border-slate-200">
        <h1 className="text-2xl font-bold mb-3 text-academic-primary">医院目录</h1>
        <p className="text-sm text-academic-light">
          覆盖 {provinces.length} 个省市 · 共 {totalHospitals.toLocaleString()} 家医院
        </p>
      </div>

      <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
        {provinces.map(p => (
          <Link
            key={p.province}
            href={`/hospitals/${encodeURIComponent(p.province)}`}
            className="group block bg-white border border-slate-200 p-5 hover:border-academic-accent hover:shadow-md transition-all"
          >
            <div className="flex items-center justify-between">
              <div>
                <h2 className="text-base font-medium text-academic-primary mb-1">{p.province}</h2>
                <p className="text-xs text-academic-muted">{p.count.toLocaleString()} 家医院</p>
              </div>
              <div className="w-8 h-8 border-l-2 border-academic-accent flex items-center justify-center text-academic-muted group-hover:text-academic-primary transition-colors">
                <svg className="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1.5} d="M9 5l7 7-7 7" />
                </svg>
              </div>
            </div>
          </Link>
        ))}
      </div>
    </div>
  );
}