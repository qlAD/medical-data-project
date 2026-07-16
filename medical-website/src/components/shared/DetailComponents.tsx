export function Section({ title, children }: { title: string; children: React.ReactNode }) {
  return (
    <section className="mb-8 pb-6 border-b border-slate-100">
      <h2 className="text-sm font-semibold text-academic-primary mb-4 tracking-wide uppercase">{title}</h2>
      {children}
    </section>
  );
}

export function MetaGrid({ items }: { items: { label: string; value: string }[] }) {
  const filtered = items.filter(i => i.value);
  if (!filtered.length) return null;
  return (
    <div className="grid grid-cols-2 sm:grid-cols-3 gap-x-6 gap-y-3">
      {filtered.map((item, i) => (
        <div key={i}>
          <span className="text-xs text-academic-muted">{item.label}</span>
          <p className="text-sm text-academic-gray mt-0.5">{item.value}</p>
        </div>
      ))}
    </div>
  );
}

export function TagList({ items }: { items: string[] }) {
  if (!items?.length) return null;
  return (
    <ul className="flex flex-wrap gap-1.5">
      {items.map((item, i) => (
        <li key={i} className="text-sm text-academic-gray bg-slate-50 border border-slate-200 px-2 py-0.5">{item}</li>
      ))}
    </ul>
  );
}

export function ProseBlock({ text }: { text: string }) {
  if (!text) return null;
  return <p className="text-sm text-academic-gray leading-relaxed whitespace-pre-line">{text}</p>;
}
