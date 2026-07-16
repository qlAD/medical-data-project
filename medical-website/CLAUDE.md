# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## ⚠️ Next.js 16 Breaking Changes

This project uses Next.js 16, which has breaking changes from earlier versions. Before writing any Next.js-specific code, read the relevant guide in `node_modules/next/dist/docs/`. Key differences:
- **Middleware is replaced by Proxy** — see `src/proxy.ts`. Export `proxy()` and `config.matcher` instead of `middleware()`.
- **Route params are `Promise`** — `params` and `searchParams` must be awaited: `const { slug } = await params`.
- **Routes use standard Web APIs** — Route handlers receive `NextRequest` (extends `Request`), not `NextApiRequest`.
- **`cookies()` is async** — `const store = await cookies()`.

## Commands

```bash
npm run dev      # Start dev server (localhost:3000)
npm run build    # Production build (pre-generates top 200 disease pages)
npm start        # Production server
npm run lint     # Run ESLint
npm test         # Vitest unit tests
npm run test:e2e # Playwright E2E (needs `npx playwright install chromium` once)
```

## Architecture

**疾病百科 (Disease Encyclopedia)** — a Chinese-language disease knowledge base covering 8,807 diseases with symptoms, causes, treatments, prevention, and medications. Data sourced from [nuolade/disease-kb](https://github.com/nuolade/disease-kb).

### Data Layer (`src/lib/data/`)

Split by concern behind a barrel (`@/lib/data`): `db.ts` (read-only connection singleton + `PAGE_SIZE`), `types.ts` (domain + row types), `categories.ts`, `diseases.ts`, `drugs.ts`, `hospitals.ts`.

Two SQLite databases using `better-sqlite3`:

| Database | Path | Mode | Purpose |
|----------|------|------|---------|
| `medical.db` | `data/medical.db` | **read-only** | Disease content, drugs, hospitals, FTS5 search, category tree |
| `users.db` | `data/users.db` | read-write (WAL) | User accounts (auto-created on first access) |

**Database patterns:**
- `getDb()` — singleton, opens medical.db read-only with WAL pragma
- `data/medical.db` is built by `scripts/seed.mjs` (one-time import from JSON source files). The running app depends only on the SQLite database, never on JSON.
- The `categories` table has `l1_slug/l1_name` (department) and `l2_slug/l2_name` (sub-department) columns with pre-computed `disease_count`
- The `diseases` table stores disease metadata columns (`category_l1`, `category_l2`, `name`, `slug`) plus a JSON `data` column containing the full `Disease` object
- `search_idx` is an FTS5 virtual table joined with `diseases` for full-text search
- `getCategories()` returns the full category tree (single JOIN, cached in memory after first call)
- Pagination is in `src/lib/data.ts` via `getSubcategoryPaginated()`; `PAGE_SIZE = 50`

### Authentication (`src/lib/auth/`)

JWT-based auth using `jose` (Edge-compatible) with HS256:

| File | Purpose |
|------|---------|
| `src/lib/auth/session.ts` | JWT encrypt/decrypt, cookie management (`httpOnly`, `sameSite: lax`) |
| `src/lib/auth/db.ts` | User CRUD in `users.db` (auto-creates table on first access) |

**Auth flow:**
1. `POST /api/auth/register` — validates input, hashes password with bcryptjs (12 rounds), creates user, sets JWT cookie
2. `POST /api/auth/login` — verifies credentials, sets JWT cookie
3. `GET /api/auth/me` — reads JWT from cookie, returns current user
4. `POST /api/auth/logout` — deletes the `token` cookie

Passwords are hashed with `bcryptjs`. The JWT secret comes from `JWT_SECRET` (see `.env.example`); `session.ts` **throws at startup if it is unset** (no hardcoded fallback). Sessions last 7 days.

### Route Protection (`src/proxy.ts`)

Next.js 16 proxy (replaces middleware). On every matched request it reads/decrypts the `token` cookie, then applies the **public-preview + login-gate** model:
- **Auth pages** (`/login`, `/register`) — redirect to `/profile` if already authenticated
- **`/profile`** — requires login
- **Content** (`/diseases`, `/drugs`, `/hospitals`) — index/nav pages and list pages 1–`FREE_PAGES` (3) are public; list page 4+ and all `…/detail/…` pages require login
- Unauthenticated hits on gated routes redirect to `/login?redirect=<path+query>` (login page sanitizes the redirect to same-site only)

### Page Routes

| Route | File | Auth Required | Notes |
|-------|------|---------------|-------|
| `/` | `src/app/page.tsx` | No | Full category tree, server-rendered |
| `/diseases`, `/diseases/[category]` | `src/app/diseases/...` | No | Category / sub-department navigation |
| `/diseases/[category]/[subcategory]` | `src/app/diseases/[category]/[subcategory]/page.tsx` | Pages 1-3 public, 4+ gated | Paginated disease list (50/page) |
| `/diseases/detail/[slug]` | `src/app/diseases/detail/[slug]/page.tsx` | Yes (via proxy) | SSG for top 200, ISR for rest |
| `/drugs`, `/drugs/[level]`, `/drugs/detail/[id]` | `src/app/drugs/...` | List 1-3 public; 4+ & detail gated | Drugs by insurance level |
| `/hospitals`, `/hospitals/[province]/[district]`, `/hospitals/detail/[id]` | `src/app/hospitals/...` | List 1-3 public; 4+ & detail gated | Hospitals by region |
| `/login` | `src/app/login/page.tsx` | Redirects if logged in | Client component form |
| `/register` | `src/app/register/page.tsx` | Redirects if logged in | Client component form |
| `/profile` | `src/app/profile/page.tsx` | Yes (via proxy) | Server component, reads session |
| `/api/auth/*` | `src/app/api/auth/*/route.ts` | No | Auth endpoints |
| `/api/search` | `src/app/api/search/route.ts` | No | FTS5 search, returns JSON |

### Components

| Component | Type | Purpose |
|-----------|------|---------|
| `SearchBar` | Client | Debounced (200ms) FTS5 search with dropdown results |
| `AuthNav` | Client | Fetches `/api/auth/me` on mount, shows login/register or username |
| `AuthForms` (`LoginForm`, `RegisterForm`) | Client | Form components with validation and API calls |
| `Pagination` | Client | Page navigation with ellipsis logic (1 … 4 5 6 … 20) |
| `HydrationMarker` | Client | Sets `data-hydrated="true"` on `<html>` for Selenium test detection |

### API Response Format

All auth endpoints return `{ success: true, user: {...} }` on success or `{ error: "message" }` with appropriate HTTP status codes (400, 401, 409, 500).

## Key Patterns

- **No mutations** — all data access is read-only (medical.db) or creates new records (users.db). Never modify existing data.
- **Client components use `'use client'` directive** — only `SearchBar`, `AuthNav`, `AuthForms`, `Pagination`, `HydrationMarker`, and `LogoutButton` are client components. Everything else is server-rendered.
- **`@/` path alias** maps to `src/` (configured in `tsconfig.json`).
- **`JWT_SECRET`** must be set in `.env.local` (see `.env.example`); the app throws at startup if it is missing — there is no fallback.
- **Static generation**: `generateStaticParams()` in disease page exports top 200 disease slugs; `dynamicParams = true` allows ISR for the rest.
