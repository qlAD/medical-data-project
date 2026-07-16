import { getCounts } from "@/lib/data";
import Link from "next/link";

export default function HomePage() {
  const counts = getCounts();

  return (
    <div className="max-w-4xl mx-auto px-6 py-16">
      <div className="text-center mb-16">
        <div className="inline-block mb-6">
          <span className="text-xs text-academic-muted tracking-widest uppercase">Medical Knowledge Database</span>
        </div>
        <h1 className="text-3xl font-bold mb-6 tracking-tight text-academic-primary">医知网</h1>
        <p className="text-sm text-academic-light max-w-xl mx-auto leading-relaxed">
          涵盖 {counts.diseases.toLocaleString()} 种疾病、{counts.drugs.toLocaleString()} 种药品、{counts.hospitals.toLocaleString()} 家医院的综合医疗数据信息平台
        </p>
        <div className="mt-4 text-xs text-academic-muted">
          大连东软信息学院 · qlAD
        </div>
      </div>

      <div className="space-y-4">
        <Link
          href="/diseases"
          className="block bg-white border border-slate-200 p-6 text-left hover:border-academic-accent transition-colors"
        >
          <div className="flex items-center justify-between">
            <div>
              <h2 className="text-lg font-semibold text-academic-primary mb-2">疾病</h2>
              <p className="text-sm text-academic-light">
                按科室分类浏览各类疾病信息，包含症状、病因、治疗等详细资料
              </p>
            </div>
            <div className="text-right">
              <span className="text-lg font-semibold text-academic-primary">{counts.diseases.toLocaleString()}</span>
              <span className="text-xs text-academic-muted ml-1">种疾病</span>
            </div>
          </div>
        </Link>

        <Link
          href="/drugs"
          className="block bg-white border border-slate-200 p-6 text-left hover:border-academic-accent transition-colors"
        >
          <div className="flex items-center justify-between">
            <div>
              <h2 className="text-lg font-semibold text-academic-primary mb-2">药品</h2>
              <p className="text-sm text-academic-light">
                覆盖国家医保药品目录，包含规格、生产企业、医保等级等信息
              </p>
            </div>
            <div className="text-right">
              <span className="text-lg font-semibold text-academic-primary">{counts.drugs.toLocaleString()}</span>
              <span className="text-xs text-academic-muted ml-1">种药品</span>
            </div>
          </div>
        </Link>

        <Link
          href="/hospitals"
          className="block bg-white border border-slate-200 p-6 text-left hover:border-academic-accent transition-colors"
        >
          <div className="flex items-center justify-between">
            <div>
              <h2 className="text-lg font-semibold text-academic-primary mb-2">医院</h2>
              <p className="text-sm text-academic-light">
                按省市地区浏览医院名录，包含等级、类型、重点科室等信息
              </p>
            </div>
            <div className="text-right">
              <span className="text-lg font-semibold text-academic-primary">{counts.hospitals.toLocaleString()}</span>
              <span className="text-xs text-academic-muted ml-1">家医院</span>
            </div>
          </div>
        </Link>
      </div>

      <div className="mt-16 pt-8 border-t border-slate-200">
        <h3 className="text-sm font-semibold text-academic-primary mb-6 text-center">数据统计</h3>
        <div className="grid grid-cols-3 gap-8">
          <div className="text-center">
            <div className="text-2xl font-semibold text-academic-primary mb-1">{counts.diseases.toLocaleString()}</div>
            <div className="text-xs text-academic-muted">疾病条目</div>
          </div>
          <div className="text-center">
            <div className="text-2xl font-semibold text-academic-primary mb-1">{counts.drugs.toLocaleString()}</div>
            <div className="text-xs text-academic-muted">药品条目</div>
          </div>
          <div className="text-center">
            <div className="text-2xl font-semibold text-academic-primary mb-1">{counts.hospitals.toLocaleString()}</div>
            <div className="text-xs text-academic-muted">医院条目</div>
          </div>
        </div>
      </div>
    </div>
  );
}
