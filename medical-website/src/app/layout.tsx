import type { Metadata } from "next";
import { Noto_Serif_SC, Noto_Sans_SC } from "next/font/google";
import SearchBar from "@/components/SearchBar";
import AuthNav from "@/components/AuthNav";
import Link from "next/link";
import "./globals.css";

const serif = Noto_Serif_SC({
  weight: ["400", "600", "700"],
  style: ["normal"],
  display: "swap",
});

const sans = Noto_Sans_SC({
  weight: ["400", "500", "600"],
  style: ["normal"],
  display: "swap",
});

export const metadata: Metadata = {
  title: "医知网 — 中文医疗数据信息平台",
  description: "涵盖8,808种疾病、93,634种药品、15,013家医院的综合医疗数据信息平台",
  authors: [{ name: "qlAD" }],
};

export default function RootLayout({ children }: { children: React.ReactNode }) {
  return (
    <html lang="zh-CN" className={`h-full ${serif.className}`}>
      <body className={`min-h-full flex flex-col bg-slate-50 ${serif.className}`}>
        <header className="border-b border-slate-200 sticky top-0 bg-white/95 backdrop-blur-sm z-50 shadow-sm">
          <div className="max-w-4xl mx-auto px-6 h-16 flex items-center justify-between gap-6">
            <div className="flex items-center gap-6 shrink-0">
              <Link href="/" className="text-lg font-bold text-academic-primary tracking-tight">
                医知网
              </Link>
              <nav className="hidden sm:flex items-center gap-5 text-sm">
                <Link 
                  href="/diseases" 
                  className="text-academic-gray hover:text-academic-primary transition-colors font-medium"
                >
                  疾病
                </Link>
                <Link 
                  href="/drugs" 
                  className="text-academic-light hover:text-academic-primary transition-colors"
                >
                  药品
                </Link>
                <Link 
                  href="/hospitals" 
                  className="text-academic-light hover:text-academic-primary transition-colors"
                >
                  医院
                </Link>
              </nav>
            </div>
            <div className="flex-1 max-w-sm hidden md:block">
              <SearchBar />
            </div>
            <AuthNav />
          </div>
        </header>
        <main className="flex-1">{children}</main>
        <footer className="border-t border-slate-200 py-10 bg-white">
          <div className="max-w-4xl mx-auto px-6">
            <div className="flex flex-col sm:flex-row items-center justify-between gap-4 text-xs text-academic-muted">
              <div className="flex flex-wrap items-center gap-4 justify-center">
                <span>数据来源：</span>
                <a 
                  href="https://github.com/nuolade/disease-kb" 
                  className="hover:text-academic-secondary transition-colors" 
                  target="_blank" 
                  rel="noopener noreferrer"
                >
                  nuolade/disease-kb
                </a>
                <span>·</span>
                <span>中国医保药品目录</span>
                <span>·</span>
                <span>医院名录</span>
              </div>
              <div className="flex items-center gap-4">
                <span>仅供学术研究使用</span>
                <span>·</span>
                <span>qlAD · 大连东软信息学院</span>
              </div>
            </div>
          </div>
        </footer>
      </body>
    </html>
  );
}