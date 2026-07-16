import { getHospitalsByDistrict, PAGE_SIZE } from "@/lib/data";
import Link from "next/link";
import { notFound } from "next/navigation";
import Pagination from "@/components/Pagination";

export default async function DistrictPage({
  params,
  searchParams,
}: {
  params: Promise<{ province: string; district: string }>;
  searchParams: Promise<{ page?: string }>;
}) {
  const { province: rawProvince, district: rawDistrict } = await params;
  const { page: pageParam } = await searchParams;

  const province = decodeURIComponent(rawProvince);
  const district = decodeURIComponent(rawDistrict);

  let page = 1;
  if (pageParam) {
    const parsed = parseInt(pageParam, 10);
    if (!isNaN(parsed) && parsed > 0) page = parsed;
  }

  const data = getHospitalsByDistrict(province, district, page, PAGE_SIZE);
  if (!data.hospitals.length && page === 1) notFound();

  const totalPages = Math.ceil(data.total / PAGE_SIZE) || 1;
  const basePath = `/hospitals/${encodeURIComponent(province)}/${encodeURIComponent(district)}`;

  const levelBadge = (lv: string) => {
    if (lv === '三级甲等') return 'bg-red-50 text-red-800 border border-red-200';
    if (lv.startsWith('三级')) return 'bg-amber-50 text-amber-800 border border-amber-200';
    if (lv.startsWith('二级')) return 'bg-blue-50 text-blue-800 border border-blue-200';
    return 'bg-slate-50 text-slate-600 border border-slate-200';
  };

  return (
    <div className="max-w-4xl mx-auto px-6 py-12">
      <nav className="text-xs text-academic-muted mb-8 flex items-center">
        <Link href="/" className="hover:text-academic-secondary">首页</Link>
        <span className="mx-2 text-academic-muted">/</span>
        <Link href="/hospitals" className="hover:text-academic-secondary">医院</Link>
        <span className="mx-2 text-academic-muted">/</span>
        <Link href={`/hospitals/${encodeURIComponent(province)}`} className="hover:text-academic-secondary">{province}</Link>
        <span className="mx-2 text-academic-muted">/</span>
        <span className="text-academic-gray">{district}</span>
      </nav>

      <div className="mb-10 pb-6 border-b border-slate-200">
        <h1 className="text-2xl font-bold mb-3 text-academic-primary">{district}</h1>
        <p className="text-sm text-academic-light">{province} · 共 {data.total.toLocaleString()} 家医院</p>
      </div>

      <div className="bg-white border border-slate-200 overflow-hidden">
        <table>
          <thead>
            <tr>
              <th className="w-1/3">医院名称</th>
              <th className="w-1/4 hidden sm:table-cell">等级</th>
              <th className="w-1/4 hidden md:table-cell">地址</th>
              <th className="w-1/4 hidden lg:table-cell">电话</th>
            </tr>
          </thead>
          <tbody>
            {data.hospitals.map(h => (
              <tr key={h.id}>
                <td>
                  <Link
                    href={`/hospitals/detail/${h.id}`}
                    className="flex items-center gap-2 text-academic-secondary hover:text-academic-primary hover:underline"
                  >
                    <span className="font-medium">{h.name}</span>
                    {h.level && (
                      <span className={`text-xs px-1.5 py-0.5 border ${levelBadge(h.level)}`}>
                        {h.level}
                      </span>
                    )}
                  </Link>
                </td>
                <td className="hidden sm:table-cell text-sm text-academic-gray">
                  {h.level || "-"}
                </td>
                <td className="hidden md:table-cell text-sm text-academic-gray">
                  {h.address || "-"}
                </td>
                <td className="hidden lg:table-cell text-sm text-academic-gray">
                  {h.phone || "-"}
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
