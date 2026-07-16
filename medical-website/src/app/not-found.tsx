import Link from 'next/link';

export default function NotFound() {
  return (
    <div className="max-w-2xl mx-auto px-6 py-20 text-center">
      <h1 className="text-6xl font-bold text-slate-200 mb-4">404</h1>
      <p className="text-academic-light mb-8">页面未找到 — 该疾病或科室可能不存在</p>
      <Link href="/" className="text-sm text-academic-secondary hover:underline">
        返回首页
      </Link>
    </div>
  );
}