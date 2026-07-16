import { getDrug, getAllDrugIds, getDiseasesForDrug } from "@/lib/data";
import { Section, MetaGrid } from "@/components/shared/DetailComponents";
import { drugInsuranceBadge } from "@/components/shared/Badges";
import Link from "next/link";
import { notFound } from "next/navigation";

export const dynamicParams = true;

export function generateStaticParams() {
  return getAllDrugIds().slice(0, 200).map(d => ({ id: String(d.id) }));
}

export default async function DrugDetailPage({ params }: { params: Promise<{ id: string }> }) {
  const { id } = await params;
  const drugId = parseInt(id, 10);
  if (isNaN(drugId)) notFound();

  const drug = getDrug(drugId);
  if (!drug) notFound();

  const relatedDiseases = getDiseasesForDrug(drugId);

  const metaItems = [
    { label: "药品名称", value: drug.registrationName },
    { label: "商品名称", value: drug.brandName !== '无' ? drug.brandName : '' },
    { label: "生产企业", value: drug.manufacturer },
    { label: "批准文号", value: drug.approvalNumber },
  ];

  const dosageItems = [
    { label: "注册剂型", value: drug.dosageForm },
    { label: "注册规格", value: drug.specification },
    { label: "包装单位", value: drug.packUnit },
    { label: "包装数量", value: drug.packCount },
    { label: "最小剂量单位", value: drug.doseUnit },
  ];

  const insuranceItems = [
    { label: "医保等级", value: drug.insuranceLevel ? `${drug.insuranceLevel}类` : '' },
    { label: "医保目录", value: drug.insuranceCategory },
    { label: "职工首付比例", value: drug.employeeCopay !== '0.00' ? drug.employeeCopay : '' },
    { label: "居民首付比例", value: drug.residentCopay !== '0.00' ? drug.residentCopay : '' },
  ];

  return (
    <div className="max-w-3xl mx-auto px-6 py-12">
      <nav className="text-xs text-academic-muted mb-8 flex items-center">
        <Link href="/" className="hover:text-academic-secondary">首页</Link>
        <span className="mx-2 text-academic-muted">/</span>
        <Link href="/drugs" className="hover:text-academic-secondary">药品</Link>
        <span className="mx-2 text-academic-muted">/</span>
        <Link href={`/drugs/${drug.insuranceLevel || '丙'}`} className="hover:text-academic-secondary">
          {drug.insuranceLevel === '甲' ? '甲类药品' : drug.insuranceLevel === '乙' ? '乙类药品' : '丙类药品'}
        </Link>
        <span className="mx-2 text-academic-muted">/</span>
        <span className="text-academic-gray">{drug.registrationName}</span>
      </nav>

      <div className="mb-8">
        <h1 className="text-2xl font-bold text-academic-primary mb-3">{drug.registrationName}</h1>
        {drug.insuranceLevel && (
          <span className={`text-xs px-2 py-0.5 border ${drugInsuranceBadge(drug.insuranceLevel)}`}>
            {drug.insuranceLevel}类
          </span>
        )}
      </div>

      <Section title="基本信息">
        <MetaGrid items={metaItems} />
      </Section>

      <Section title="规格信息">
        <MetaGrid items={dosageItems} />
      </Section>

      {(drug.insuranceLevel || drug.insuranceCategory) && (
        <Section title="医保信息">
          <MetaGrid items={insuranceItems} />
        </Section>
      )}

      <Section title="相关疾病">
        {relatedDiseases.length > 0 ? (
          <ul className="flex flex-wrap gap-1.5">
            {relatedDiseases.map(d => (
              <li key={d.slug}>
                <Link
                  href={`/diseases/detail/${d.slug}`}
                  className="text-sm text-academic-secondary bg-blue-50 border border-blue-200 px-2 py-0.5 hover:underline"
                >
                  {d.name}
                </Link>
              </li>
            ))}
          </ul>
        ) : (
          <p className="text-sm text-academic-muted">暂无相关疾病数据</p>
        )}
      </Section>
    </div>
  );
}
