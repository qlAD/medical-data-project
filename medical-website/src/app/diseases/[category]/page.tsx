import { getCategory } from "@/lib/data";
import Link from "next/link";
import { notFound } from "next/navigation";

export default async function CategoryPage({ params }: { params: Promise<{ category: string }> }) {
  const { category: raw } = await params;
  const slug = decodeURIComponent(raw);

  const cat = getCategory(slug);
  if (!cat) notFound();
  const total = cat.subcategories.reduce((s, sub) => s + sub.diseaseCount, 0);

  return (
    <div className="max-w-4xl mx-auto px-6 py-12">
      <nav className="text-xs text-academic-muted mb-8 flex items-center">
        <Link href="/" className="hover:text-academic-secondary">首页</Link>
        <span className="mx-2 text-academic-muted">/</span>
        <Link href="/diseases" className="hover:text-academic-secondary">疾病</Link>
        <span className="mx-2 text-academic-muted">/</span>
        <span className="text-academic-gray">{cat.name}</span>
      </nav>

      <div className="mb-10 pb-6 border-b border-slate-200">
        <h1 className="text-2xl font-bold mb-3 text-academic-primary">{cat.name}</h1>
        <p className="text-sm text-academic-light">
          {cat.subcategories.length} 个子科室 · 共 {total.toLocaleString()} 种疾病
        </p>
      </div>

      <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
        {cat.subcategories.map(sub => (
          <Link
            key={sub.slug}
            href={`/diseases/${cat.slug}/${sub.slug}`}
            className="group block bg-white border border-slate-200 p-5 hover:border-academic-accent hover:shadow-md transition-all"
          >
            <div className="flex items-center justify-between">
              <div>
                <h2 className="text-base font-medium text-academic-primary mb-1">{sub.name}</h2>
                <p className="text-xs text-academic-muted">{sub.diseaseCount.toLocaleString()} 种疾病</p>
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