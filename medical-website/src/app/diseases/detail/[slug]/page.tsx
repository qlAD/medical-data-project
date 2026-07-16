import { getAllDiseaseSlugs, getDisease, findDiseaseCategories, getDrugsForDisease } from "@/lib/data";
import { Section, MetaGrid, TagList, ProseBlock } from "@/components/shared/DetailComponents";
import { insuranceBadge } from "@/components/shared/Badges";
import Link from "next/link";
import { notFound } from "next/navigation";

export const dynamicParams = true;

export function generateStaticParams() {
  const all = getAllDiseaseSlugs();
  return all.slice(0, 200);
}

export default async function DiseasePage({ params }: { params: Promise<{ slug: string }> }) {
  const { slug: raw } = await params;
  const slug = decodeURIComponent(raw);
  const disease = getDisease(slug);
  if (!disease) notFound();
  const cats = findDiseaseCategories(slug);
  const cat = cats?.category;
  const sub = cats?.subcategory;

  const linkedDrugs = getDrugsForDisease(slug);

  const metaItems = [
    { label: "治疗周期", value: disease.cureLasttime },
    { label: "治愈概率", value: disease.curedProb },
    { label: "治疗费用", value: disease.costMoney },
    { label: "医保状态", value: disease.yibaoStatus === "否" ? "非医保" : disease.yibaoStatus },
    { label: "发病率", value: disease.getProb },
    { label: "传播方式", value: disease.getWay },
  ];

  return (
    <div className="max-w-3xl mx-auto px-6 py-12">
      <nav className="text-xs text-academic-muted mb-8 flex items-center">
        <Link href="/" className="hover:text-academic-secondary">首页</Link>
        <span className="mx-2 text-academic-muted">/</span>
        <Link href="/diseases" className="hover:text-academic-secondary">疾病</Link>
        {cat && (<><span className="mx-2 text-academic-muted">/</span><Link href={`/diseases/${cat.slug}`} className="hover:text-academic-secondary">{cat.name}</Link></>)}
        {cat && sub && (<><span className="mx-2 text-academic-muted">/</span><Link href={`/diseases/${cat.slug}/${sub.slug}`} className="hover:text-academic-secondary">{sub.name}</Link></>)}
        <span className="mx-2 text-academic-muted">/</span>
        <span className="text-academic-gray">{disease.name}</span>
      </nav>

      <div className="mb-8">
        <h1 className="text-2xl font-bold text-academic-primary mb-3">{disease.name}</h1>
        <div className="flex flex-wrap items-center gap-2">
          {sub && (
            <span className="text-xs px-2 py-0.5 bg-blue-50 text-blue-800 border border-blue-200">{sub.name}</span>
          )}
          {disease.yibaoStatus && disease.yibaoStatus !== "否" && (
            <span className={`text-xs px-2 py-0.5 border ${insuranceBadge(disease.yibaoStatus)}`}>
              {disease.yibaoStatus}
            </span>
          )}
        </div>
      </div>

      {cat && sub && (
        <div className="text-xs text-academic-muted mb-8">
          {cat.name} · {sub.name}
        </div>
      )}

      <Section title="基本信息">
        <MetaGrid items={metaItems} />
      </Section>

      {disease.desc && (
        <Section title="疾病简介">
          <ProseBlock text={disease.desc} />
        </Section>
      )}

      {disease.symptom && disease.symptom.length > 0 && (
        <Section title="典型症状">
          <TagList items={disease.symptom} />
        </Section>
      )}

      {(disease.cause || disease.prevent) && (
        <div className="grid grid-cols-1 md:grid-cols-2 gap-8 mb-8">
          {disease.cause && (
            <div className="pb-6 border-b md:border-b-0 md:border-r border-slate-100">
              <h2 className="text-sm font-semibold text-academic-primary mb-4 tracking-wide uppercase">病因</h2>
              <ProseBlock text={disease.cause} />
            </div>
          )}
          {disease.prevent && (
            <div className="pb-6 border-b md:border-b-0 md:border-r border-slate-100">
              <h2 className="text-sm font-semibold text-academic-primary mb-4 tracking-wide uppercase">预防</h2>
              <ProseBlock text={disease.prevent} />
            </div>
          )}
        </div>
      )}

      {(disease.cureDepartment?.length > 0 || disease.cureWay?.length > 0 || disease.recommandDrug?.length > 0) && (
        <Section title="治疗信息">
          <div className="space-y-4">
            {disease.cureDepartment?.length > 0 && (
              <div>
                <span className="text-xs text-academic-muted">就诊科室</span>
                <TagList items={disease.cureDepartment} />
              </div>
            )}
            {disease.cureWay?.length > 0 && (
              <div>
                <span className="text-xs text-academic-muted">治疗方式</span>
                <TagList items={disease.cureWay} />
              </div>
            )}
            {disease.recommandDrug?.length > 0 && (
              <div>
                <span className="text-xs text-academic-muted">推荐药品</span>
                <TagList items={disease.recommandDrug} />
              </div>
            )}
          </div>
        </Section>
      )}

      {linkedDrugs.length > 0 && (
        <Section title="相关药品">
          <ul className="flex flex-wrap gap-1.5">
            {linkedDrugs.map(d => (
              <li key={d.id}>
                <Link
                  href={`/drugs/detail/${d.id}`}
                  className="text-sm text-academic-secondary bg-blue-50 border border-blue-200 px-2 py-0.5 hover:underline"
                >
                  {d.registrationName}
                  {d.insuranceLevel && (
                    <span className="text-xs text-academic-muted ml-1">({d.insuranceLevel}类)</span>
                  )}
                </Link>
              </li>
            ))}
          </ul>
        </Section>
      )}

      {disease.easyGet && (
        <Section title="易感人群">
          <ProseBlock text={disease.easyGet} />
        </Section>
      )}

      {((disease.doEat?.length ?? 0) > 0 || (disease.notEat?.length ?? 0) > 0 || (disease.recommandEat?.length ?? 0) > 0) && (
        <Section title="饮食建议">
          <div className="space-y-4">
            {(disease.doEat?.length ?? 0) > 0 && (
              <div>
                <span className="text-xs text-emerald-700">宜吃</span>
                <TagList items={disease.doEat!} />
              </div>
            )}
            {(disease.notEat?.length ?? 0) > 0 && (
              <div>
                <span className="text-xs text-red-700">忌吃</span>
                <TagList items={disease.notEat!} />
              </div>
            )}
            {(disease.recommandEat?.length ?? 0) > 0 && (
              <div>
                <span className="text-xs text-academic-secondary">推荐食谱</span>
                <TagList items={disease.recommandEat!} />
              </div>
            )}
          </div>
        </Section>
      )}

      {(disease.check?.length > 0 || disease.acompany?.length > 0) && (
        <div className="grid grid-cols-1 md:grid-cols-2 gap-8 mb-8">
          {disease.check?.length > 0 && (
            <div className="pb-6 border-b md:border-b-0 md:border-r border-slate-100">
              <h2 className="text-sm font-semibold text-academic-primary mb-4 tracking-wide uppercase">检查项目</h2>
              <TagList items={disease.check} />
            </div>
          )}
          {disease.acompany?.length > 0 && (
            <div className="pb-6 border-b md:border-b-0 md:border-r border-slate-100">
              <h2 className="text-sm font-semibold text-academic-primary mb-4 tracking-wide uppercase">并发症</h2>
              <TagList items={disease.acompany} />
            </div>
          )}
        </div>
      )}
    </div>
  );
}
