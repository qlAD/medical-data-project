import { getCategory, getSubcategoryPaginated, PAGE_SIZE } from "@/lib/data";
import Link from "next/link";
import { notFound } from "next/navigation";
import Pagination from "@/components/Pagination";

export default async function SubcategoryPage({
  params,
  searchParams,
}: {
  params: Promise<{ category: string; subcategory: string }>;
  searchParams: Promise<{ page?: string }>;
}) {
  const { category: rawCat, subcategory: rawSub } = await params;
  const { page: pageParam } = await searchParams;

  const catSlug = decodeURIComponent(rawCat);
  const subSlug = decodeURIComponent(rawSub);

  let page = 1;
  if (pageParam) {
    const parsed = parseInt(pageParam, 10);
    if (!isNaN(parsed) && parsed > 0) page = parsed;
  }

  const cat = getCategory(catSlug);
  const page1 = getSubcategoryPaginated(catSlug, subSlug, 1, PAGE_SIZE);
  if (!cat || !page1) notFound();

  const totalPages = Math.ceil(page1.total / PAGE_SIZE) || 1;
  if (page > totalPages) page = totalPages;

  const data = page === 1 ? page1 : getSubcategoryPaginated(catSlug, subSlug, page, PAGE_SIZE);
  if (!data) notFound();

  const basePath = `/diseases/${cat.slug}/${subSlug}`;

  return (
    <div className="max-w-4xl mx-auto px-6 py-12">
      <nav className="text-xs text-academic-muted mb-8 flex items-center">
        <Link href="/" className="hover:text-academic-secondary">首页</Link>
        <span className="mx-2 text-academic-muted">/</span>
        <Link href="/diseases" className="hover:text-academic-secondary">疾病</Link>
        <span className="mx-2 text-academic-muted">/</span>
        <Link href={`/diseases/${cat.slug}`} className="hover:text-academic-secondary">{cat.name}</Link>
        <span className="mx-2 text-academic-muted">/</span>
        <span className="text-academic-gray">{data.name}</span>
      </nav>

      <div className="mb-10 pb-6 border-b border-slate-200">
        <h1 className="text-2xl font-bold mb-3 text-academic-primary">{data.name}</h1>
        <p className="text-sm text-academic-light">{cat.name} · 共 {data.total.toLocaleString()} 种疾病</p>
      </div>

      <div className="bg-white border border-slate-200 overflow-hidden">
        <table>
          <thead>
            <tr>
              <th className="w-1/3">疾病名称</th>
              <th className="w-1/4 hidden sm:table-cell">治疗周期</th>
              <th className="w-1/4 hidden md:table-cell">治愈率</th>
              <th className="w-1/4 hidden lg:table-cell">治疗费用</th>
            </tr>
          </thead>
          <tbody>
            {data.diseases.map(d => (
              <tr key={d.slug}>
                <td>
                  <Link
                    href={`/diseases/detail/${d.slug}`}
                    className="flex items-center gap-2 text-academic-secondary hover:text-academic-primary hover:underline"
                  >
                    <span className="font-medium">{d.name}</span>
                    {d.yibaoStatus && d.yibaoStatus !== "否" && d.yibaoStatus !== "null" && (
                      <span className="text-xs px-1.5 py-0.5 bg-emerald-50 text-emerald-800 border border-emerald-200">
                        {d.yibaoStatus}
                      </span>
                    )}
                  </Link>
                </td>
                <td className="hidden sm:table-cell text-sm text-academic-gray">
                  {d.cureLasttime && d.cureLasttime !== "null" ? d.cureLasttime : "-"}
                </td>
                <td className="hidden md:table-cell text-sm text-academic-gray">
                  {d.curedProb && d.curedProb !== "null" ? d.curedProb : "-"}
                </td>
                <td className="hidden lg:table-cell text-sm text-academic-gray">
                  {d.costMoney && d.costMoney !== "null" ? d.costMoney : "-"}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      <Pagination currentPage={page} totalPages={totalPages} basePath={basePath} />
    </div>
  );
}
