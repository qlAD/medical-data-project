import { getDrugsByInsurance, PAGE_SIZE } from "@/lib/data";
import Link from "next/link";
import { notFound } from "next/navigation";
import Pagination from "@/components/Pagination";

export default async function DrugsByLevelPage({
  params,
  searchParams,
}: {
  params: Promise<{ level: string }>;
  searchParams: Promise<{ page?: string }>;
}) {
  const { level: rawLevel } = await params;
  const { page: pageParam } = await searchParams;

  const level = decodeURIComponent(rawLevel);

  let page = 1;
  if (pageParam) {
    const parsed = parseInt(pageParam, 10);
    if (!isNaN(parsed) && parsed > 0) page = parsed;
  }

  const validLevels = ['甲', '乙', '丙'];
  if (!validLevels.includes(level)) notFound();

  const data = getDrugsByInsurance(level, page, PAGE_SIZE);
  const totalPages = Math.ceil(data.total / PAGE_SIZE) || 1;

  const insuranceLabel = (lv: string) => {
    if (lv === '甲') return '甲类药品';
    if (lv === '乙') return '乙类药品';
    return '丙类药品';
  };

  const insuranceDesc = (lv: string) => {
    if (lv === '甲') return '医保报销比例高';
    if (lv === '乙') return '部分报销';
    return '自费药品';
  };

  const insuranceBadge = (lv: string) => {
    if (lv === '甲') return 'bg-emerald-50 text-emerald-800 border border-emerald-200';
    if (lv === '乙') return 'bg-blue-50 text-blue-800 border border-blue-200';
    return 'bg-slate-50 text-slate-600 border border-slate-200';
  };

  return (
    <div className="max-w-4xl mx-auto px-6 py-12">
      <nav className="text-xs text-academic-muted mb-8 flex items-center">
        <Link href="/" className="hover:text-academic-secondary">首页</Link>
        <span className="mx-2 text-academic-muted">/</span>
        <Link href="/drugs" className="hover:text-academic-secondary">药品</Link>
        <span className="mx-2 text-academic-muted">/</span>
        <span className="text-academic-gray">{insuranceLabel(level)}</span>
      </nav>

      <div className="mb-10 pb-6 border-b border-slate-200">
        <h1 className="text-2xl font-bold mb-3 text-academic-primary">{insuranceLabel(level)}</h1>
        <p className="text-sm text-academic-light">{insuranceDesc(level)} · 共 {data.total.toLocaleString()} 种药品</p>
      </div>

      <div className="bg-white border border-slate-200 overflow-hidden">
        <table>
          <thead>
            <tr>
              <th className="w-1/3">药品名称</th>
              <th className="w-1/4 hidden sm:table-cell">生产企业</th>
              <th className="w-1/4 hidden md:table-cell">剂型</th>
              <th className="w-1/4 hidden lg:table-cell">规格</th>
            </tr>
          </thead>
          <tbody>
            {data.drugs.map(d => (
              <tr key={d.id}>
                <td>
                  <Link
                    href={`/drugs/detail/${d.id}`}
                    className="flex items-center gap-2 text-academic-secondary hover:text-academic-primary hover:underline"
                  >
                    <span className="font-medium">{d.registrationName}</span>
                    {d.insuranceLevel && (
                      <span className={`text-xs px-1.5 py-0.5 border ${insuranceBadge(d.insuranceLevel)}`}>
                        {d.insuranceLevel}类
                      </span>
                    )}
                  </Link>
                </td>
                <td className="hidden sm:table-cell text-sm text-academic-gray">
                  {d.manufacturer || "-"}
                </td>
                <td className="hidden md:table-cell text-sm text-academic-gray">
                  {d.dosageForm || "-"}
                </td>
                <td className="hidden lg:table-cell text-sm text-academic-gray">
                  {d.specification || "-"}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      <Pagination currentPage={page} totalPages={totalPages} basePath={`/drugs/${level}`} />
    </div>
  );
}
