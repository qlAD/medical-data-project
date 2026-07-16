import { getDrugCount } from "@/lib/data";
import Link from "next/link";

export default function DrugsPage() {
  const totalDrugs = getDrugCount();

  const insuranceItems = [
    { level: '甲', label: '甲类药品', desc: '医保报销比例高' },
    { level: '乙', label: '乙类药品', desc: '部分报销' },
    { level: '丙', label: '丙类药品', desc: '自费药品' },
  ];

  return (
    <div className="max-w-4xl mx-auto px-6 py-12">
      <nav className="text-xs text-academic-muted mb-8 flex items-center">
        <Link href="/" className="hover:text-academic-secondary">首页</Link>
        <span className="mx-2 text-academic-muted">/</span>
        <span className="text-academic-gray">药品</span>
      </nav>

      <div className="mb-10 pb-6 border-b border-slate-200">
        <h1 className="text-2xl font-bold mb-3 text-academic-primary">药品目录</h1>
        <p className="text-sm text-academic-light">共 {totalDrugs.toLocaleString()} 种药品</p>
      </div>

      <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
        {insuranceItems.map(item => (
          <Link
            key={item.level}
            href={`/drugs/${item.level}`}
            className="group block bg-white border border-slate-200 p-5 hover:border-academic-accent hover:shadow-md transition-all"
          >
            <div className="flex items-center justify-between">
              <div>
                <h2 className="text-base font-semibold text-academic-primary mb-1">{item.label}</h2>
                <p className="text-xs text-academic-muted">{item.desc}</p>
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