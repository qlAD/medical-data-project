import { getHospital, getAllHospitalIds } from "@/lib/data";
import { Section, MetaGrid, TagList } from "@/components/shared/DetailComponents";
import { levelBadge } from "@/components/shared/Badges";
import Link from "next/link";
import { notFound } from "next/navigation";

export const dynamicParams = true;

export function generateStaticParams() {
  return getAllHospitalIds().slice(0, 200).map(h => ({ id: String(h.id) }));
}

export default async function HospitalDetailPage({
  params,
}: {
  params: Promise<{ id: string }>;
}) {
  const { id } = await params;
  const hospitalId = parseInt(id, 10);
  if (isNaN(hospitalId)) notFound();

  const hospital = getHospital(hospitalId);
  if (!hospital) notFound();

  const contactItems = [
    { label: "地址", value: hospital.address },
    { label: "电话", value: hospital.phone },
    { label: "网站", value: hospital.website },
    { label: "邮编", value: hospital.postalCode },
  ];

  return (
    <div className="max-w-3xl mx-auto px-6 py-12">
      <nav className="text-xs text-academic-muted mb-8 flex items-center">
        <Link href="/" className="hover:text-academic-secondary">首页</Link>
        <span className="mx-2 text-academic-muted">/</span>
        <Link href="/hospitals" className="hover:text-academic-secondary">医院</Link>
        <span className="mx-2 text-academic-muted">/</span>
        <Link
          href={`/hospitals/${encodeURIComponent(hospital.provinceCity)}`}
          className="hover:text-academic-secondary"
        >
          {hospital.provinceCity}
        </Link>
        <span className="mx-2 text-academic-muted">/</span>
        <span className="text-academic-gray">{hospital.name}</span>
      </nav>

      <div className="mb-8">
        <h1 className="text-2xl font-bold text-academic-primary mb-3">{hospital.name}</h1>
        <div className="flex flex-wrap items-center gap-2">
          {hospital.level && (
            <span className={`text-xs px-2 py-0.5 border ${levelBadge(hospital.level)}`}>{hospital.level}</span>
          )}
          {hospital.hospitalType && (
            <span className="text-xs text-academic-muted">{hospital.hospitalType}</span>
          )}
        </div>
      </div>

      <div className="text-xs text-academic-muted mb-8">
        {hospital.provinceCity} · {hospital.cityDistrict}
      </div>

      <Section title="联系方式">
        <MetaGrid items={contactItems} />
      </Section>

      {hospital.keyDepartments.length > 0 && (
        <Section title="重点科室">
          <TagList items={hospital.keyDepartments} />
        </Section>
      )}
    </div>
  );
}
