import {useState} from 'react'
import {NavLink, Outlet} from 'react-router-dom'
import {ENTITY_LABELS, type EntityType} from '../types'

const entities: EntityType[] = ['disease', 'drug', 'hospital']

const navLinkClass = ({isActive}: { isActive: boolean }) =>
    `text-sm transition-colors ${
        isActive
            ? 'text-academic-primary font-medium'
            : 'text-academic-light hover:text-academic-primary'
    }`

export default function Layout() {
    const [menuOpen, setMenuOpen] = useState(false)

    const navLinks = (
        <>
            {entities.map((e) => (
                <NavLink key={e} to={`/${e}`} className={navLinkClass}>
                    {ENTITY_LABELS[e]}
                </NavLink>
            ))}
            <NavLink to="/export" className={navLinkClass}>
                导出
            </NavLink>
        </>
    )

    return (
        <div className="min-h-full flex flex-col">
            <header className="border-b border-slate-200 sticky top-0 bg-white/95 backdrop-blur-sm z-50 shadow-sm">
                <div className="max-w-4xl mx-auto px-6 h-16 flex items-center justify-between gap-6">
                    <NavLink to="/"
                             className="text-lg font-bold text-academic-primary tracking-tight hover:no-underline shrink-0">
                        数据管线
                    </NavLink>

                    <nav className="hidden sm:flex items-center gap-5 text-sm" aria-label="主导航">
                        {navLinks}
                    </nav>

                    <button
                        className="sm:hidden text-academic-primary p-2"
                        onClick={() => setMenuOpen(v => !v)}
                        aria-label={menuOpen ? '关闭菜单' : '打开菜单'}
                    >
                        <svg width="20" height="20" viewBox="0 0 20 20" fill="none" stroke="currentColor"
                             strokeWidth="2">
                            {menuOpen
                                ? <path d="M5 5l10 10M15 5L5 15"/>
                                : <path d="M3 5h14M3 10h14M3 15h14"/>
                            }
                        </svg>
                    </button>
                </div>

                {menuOpen && (
                    <nav className="sm:hidden border-t border-slate-100 bg-white px-6 py-3 flex flex-col gap-3"
                         aria-label="移动导航">
                        {navLinks}
                    </nav>
                )}
            </header>

            <main className="flex-1">
                <Outlet/>
            </main>

            <footer className="border-t border-slate-200 py-10 bg-white">
                <div className="max-w-4xl mx-auto px-6">
                    <div className="text-xs text-academic-muted text-center">
                        医疗数据管线 · 仅供学术研究使用
                    </div>
                </div>
            </footer>
        </div>
    )
}
