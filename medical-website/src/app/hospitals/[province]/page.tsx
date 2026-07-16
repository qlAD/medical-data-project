import { getDistricts } from "@/lib/data";
import Link from "next/link";
import { notFound } from "next/navigation";

export default async function ProvincePage({
  params,
}: {
  params: Promise<{ province: string }>;
}) {
  const { province: rawProvince } = await params;
  const province = decodeURIComponent(rawProvince);
  const districts = getDistricts(province);

  if (!districts.length) notFound();

  const totalInProvince = districts.reduce((sum, d) => sum + d.count, 0);

  return (
    <div className="max-w-4xl mx-auto px-6 py-12">
      <nav className="text-xs text-academic-muted mb-8 flex items-center">
        <Link href="/" className="hover:text-academic-secondary">首页</Link>
        <span className="mx-2 text-academic-muted">/</span>
        <Link href="/hospitals" className="hover:text-academic-secondary">医院</Link>
        <span className="mx-2 text-academic-muted">/</span>
        <span className="text-academic-gray">{province}</span>
      </nav>

      <div className="mb-10 pb-6 border-b border-slate-200">
        <h1 className="text-2xl font-bold mb-3 text-academic-primary">{province}</h1>
        <p className="text-sm text-academic-light">{districts.length} 个区县 · 共 {totalInProvince.toLocaleString()} 家医院</p>
      </div>

      <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
        {districts.map(d => (
          <Link
            key={d.district}
            href={`/hospitals/${encodeURIComponent(province)}/${encodeURIComponent(d.district)}`}
            className="group block bg-white border border-slate-200 p-5 hover:border-academic-accent hover:shadow-md transition-all"
          >
            <div className="flex items-center justify-between">
              <div>
                <h2 className="text-base font-medium text-academic-primary mb-1">{d.district}</h2>
                <p className="text-xs text-academic-muted">{d.count.toLocaleString()} 家医院</p>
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