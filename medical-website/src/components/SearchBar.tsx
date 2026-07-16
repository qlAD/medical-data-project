"use client";

import { useState, useEffect, useRef } from "react";
import Link from "next/link";

interface SearchEntry {
  name: string; slug: string; category: string; symptoms: string; desc: string;
}

export default function SearchBar() {
  const [query, setQuery] = useState("");
  const [results, setResults] = useState<SearchEntry[]>([]);
  const [open, setOpen] = useState(false);
  const [error, setError] = useState(false);
  const debounceRef = useRef<ReturnType<typeof setTimeout> | null>(null);
  const abortRef = useRef<AbortController | null>(null);
  const containerRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    function handleClick(e: MouseEvent) {
      if (containerRef.current && !containerRef.current.contains(e.target as Node)) setOpen(false);
    }
    document.addEventListener("mousedown", handleClick);
    return () => document.removeEventListener("mousedown", handleClick);
  }, []);

  function handleChange(value: string) {
    setQuery(value);
    setError(false);
    if (debounceRef.current) clearTimeout(debounceRef.current);

    if (abortRef.current) abortRef.current.abort();

    if (value.length < 1) { setResults([]); setOpen(false); return; }

    debounceRef.current = setTimeout(async () => {
      const controller = new AbortController();
      abortRef.current = controller;
      try {
        const res = await fetch(`/api/search?q=${encodeURIComponent(value)}`, {
          signal: controller.signal,
        });
        if (!controller.signal.aborted) {
          const data = await res.json();
          setResults(Array.isArray(data) ? data : []);
          setOpen(true);
        }
      } catch (e: unknown) {
        if (e instanceof DOMException && e.name === 'AbortError') return;
        setError(true);
      }
    }, 200);
  }

  return (
    <div ref={containerRef} className="relative w-full">
      <input
        type="text"
        value={query}
        onChange={e => handleChange(e.target.value)}
        onFocus={() => (results.length > 0 || error) && setOpen(true)}
        placeholder="搜索疾病、症状..."
        maxLength={200}
        className="w-full px-4 py-2 border border-slate-200 text-sm focus:outline-none focus:border-academic-accent bg-white"
      />
      {open && results.length > 0 && (
        <div className="absolute top-full mt-1 w-full bg-white border border-slate-200 max-h-80 overflow-y-auto z-50">
          {results.map(r => (
            <Link
              key={r.slug}
              href={`/diseases/detail/${r.slug}`}
              onClick={() => { setOpen(false); setQuery(""); }}
              className="block px-4 py-2.5 hover:bg-slate-50 border-b border-slate-100 last:border-b-0"
            >
              <div className="font-medium text-sm text-academic-gray">{r.name}</div>
              <div className="text-xs text-academic-muted mt-0.5">{r.category}</div>
            </Link>
          ))}
        </div>
      )}
      {open && query.length >= 1 && results.length === 0 && !error && (
        <div className="absolute top-full mt-1 w-full bg-white border border-slate-200 p-4 text-xs text-academic-muted z-50">
          未找到相关疾病
        </div>
      )}
      {open && error && (
        <div className="absolute top-full mt-1 w-full bg-white border border-slate-200 p-4 text-xs text-red-600 z-50">
          搜索失败，请重试
        </div>
      )}
    </div>
  );
}
