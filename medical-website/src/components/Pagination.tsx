"use client";

import Link from "next/link";

interface PaginationProps {
  currentPage: number;
  totalPages: number;
  basePath: string;
}

function range(start: number, end: number): number[] {
  const result: number[] = [];
  for (let i = start; i <= end; i++) result.push(i);
  return result;
}

function getPageNumbers(current: number, total: number): (number | "...")[] {
  if (total <= 7) return range(1, total);

  const pages: (number | "...")[] = [];

  pages.push(1);

  if (current > 3) {
    pages.push("...");
  }

  const start = Math.max(2, current - 1);
  const end = Math.min(total - 1, current + 1);
  for (let i = start; i <= end; i++) {
    pages.push(i);
  }

  if (current < total - 2) {
    pages.push("...");
  }

  pages.push(total);

  return pages;
}

export default function Pagination({ currentPage, totalPages, basePath }: PaginationProps) {
  if (totalPages <= 1) return null;

  const pages = getPageNumbers(currentPage, totalPages);

  return (
    <nav className="flex items-center justify-center gap-1 mt-10 pt-8 border-t border-slate-200">
      {currentPage > 1 ? (
        <Link
          href={`${basePath}?page=${currentPage - 1}`}
          className="px-3 py-1.5 text-sm text-academic-gray border border-slate-200 hover:border-academic-accent hover:text-academic-primary transition-colors"
        >
          上一页
        </Link>
      ) : (
        <span className="px-3 py-1.5 text-sm text-academic-muted border border-slate-100 cursor-not-allowed">
          上一页
        </span>
      )}

      {pages.map((p, i) =>
        p === "..." ? (
          <span key={`ellipsis-${i}`} className="px-2 text-sm text-academic-muted">
            ...
          </span>
        ) : (
          <Link
            key={p}
            href={p === 1 ? basePath : `${basePath}?page=${p}`}
            className={
              p === currentPage
                ? "px-3 py-1.5 text-sm font-semibold text-white bg-academic-primary border border-academic-primary"
                : "px-3 py-1.5 text-sm text-academic-gray border border-slate-200 hover:border-academic-accent hover:text-academic-primary transition-colors"
            }
          >
            {p}
          </Link>
        )
      )}

      {currentPage < totalPages ? (
        <Link
          href={`${basePath}?page=${currentPage + 1}`}
          className="px-3 py-1.5 text-sm text-academic-gray border border-slate-200 hover:border-academic-accent hover:text-academic-primary transition-colors"
        >
          下一页
        </Link>
      ) : (
        <span className="px-3 py-1.5 text-sm text-academic-muted border border-slate-100 cursor-not-allowed">
          下一页
        </span>
      )}
    </nav>
  );
}
