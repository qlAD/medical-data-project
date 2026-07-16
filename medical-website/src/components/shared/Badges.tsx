export function insuranceBadge(status: string): string {
  if (!status || status === "否") return "bg-slate-50 text-slate-600 border border-slate-200";
  return "bg-emerald-50 text-emerald-800 border border-emerald-200";
}

export function drugInsuranceBadge(lv: string): string {
  const colors: Record<string, string> = {
    '甲': 'bg-emerald-50 text-emerald-800 border border-emerald-200',
    '乙': 'bg-blue-50 text-blue-800 border border-blue-200',
    '丙': 'bg-slate-50 text-slate-600 border border-slate-200',
  };
  return colors[lv] || 'bg-slate-50 text-slate-600 border border-slate-200';
}

export function levelBadge(lv: string): string {
  if (lv === '三级甲等') return 'bg-red-50 text-red-800 border border-red-200';
  if (lv.startsWith('三级')) return 'bg-amber-50 text-amber-800 border border-amber-200';
  if (lv.startsWith('二级')) return 'bg-blue-50 text-blue-800 border border-blue-200';
  return 'bg-slate-50 text-slate-600 border border-slate-200';
}
