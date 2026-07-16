import { NextResponse } from 'next/server';
import type { NextRequest } from 'next/server';
import { decrypt } from '@/lib/auth/session';

const FREE_PAGES = 3;

const sessionCache = new Map<string, { payload: object; ts: number }>();
const SESSION_CACHE_TTL = 30_000; // 30 秒

const CONTENT_SECTIONS = ['diseases', 'drugs', 'hospitals'];

function contentRequiresAuth(pathname: string, page: number): boolean {
  const seg = pathname.split('/').filter(Boolean);
  const section = seg[0];
  if (!CONTENT_SECTIONS.includes(section)) return false;

  if (seg[1] === 'detail') return false;

  const isList =
    (section === 'diseases' && seg.length === 3) ||
    (section === 'drugs' && seg.length === 2) ||
    (section === 'hospitals' && seg.length === 3);

  return isList && page > FREE_PAGES;
}

function parsePage(value: string | null): number {
  if (!value) return 1;
  const parsed = parseInt(value, 10);
  return !isNaN(parsed) && parsed > 0 ? parsed : 1;
}

export async function proxy(request: NextRequest) {
  const { pathname, searchParams } = request.nextUrl;
  const token = request.cookies.get('token')?.value;

  let isAuthenticated = false;
  if (token) {
    const cached = sessionCache.get(token);
    if (cached && Date.now() - cached.ts < SESSION_CACHE_TTL) {
      isAuthenticated = true;
    } else {
      const session = await decrypt(token);
      isAuthenticated = !!session;
      if (isAuthenticated) {
        sessionCache.set(token, { payload: session!, ts: Date.now() });
        if (sessionCache.size > 1000) {
          const now = Date.now();
          for (const [k, v] of sessionCache) {
            if (now - v.ts > SESSION_CACHE_TTL) sessionCache.delete(k);
          }
        }
      }
    }
  }

  if (pathname === '/login' || pathname === '/register') {
    if (isAuthenticated) {
      return NextResponse.redirect(new URL('/profile', request.url));
    }
    return NextResponse.next();
  }

  const page = parsePage(searchParams.get('page'));
  const needsAuth =
    pathname.startsWith('/profile') || contentRequiresAuth(pathname, page);

  if (needsAuth && !isAuthenticated) {
    const loginUrl = new URL('/login', request.url);
    loginUrl.searchParams.set('redirect', pathname + request.nextUrl.search);
    return NextResponse.redirect(loginUrl);
  }

  return NextResponse.next();
}

export const config = {
  matcher: [
    '/profile/:path*',
    '/login',
    '/register',
    '/diseases/:path*',
    '/drugs/:path*',
    '/hospitals/:path*',
  ],
};
