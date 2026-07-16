import { getDb } from './db';
import type { Category, EntityCounts, Subcategory } from './types';

let _countsCache: { counts: EntityCounts; ts: number } | null = null;
const COUNTS_CACHE_TTL = 60_000; // 1 分钟

export function getCounts(): EntityCounts {
  if (_countsCache && Date.now() - _countsCache.ts < COUNTS_CACHE_TTL) {
    return _countsCache.counts;
  }
  const db = getDb();
  const row = db.prepare(`
    SELECT
      (SELECT COUNT(*) FROM diseases)   AS diseases,
      (SELECT COUNT(*) FROM drugs)      AS drugs,
      (SELECT COUNT(*) FROM hospitals)  AS hospitals,
      (SELECT COUNT(DISTINCT l1_slug) FROM categories) AS categories
  `).get() as { diseases: number; drugs: number; hospitals: number; categories: number };
  _countsCache = { counts: row, ts: Date.now() };
  return row;
}

export function getCategory(slug: string): Category | undefined {
  const db = getDb();
  const l1 = db.prepare(
    'SELECT DISTINCT l1_name FROM categories WHERE l1_slug = ?'
  ).get(slug) as { l1_name: string } | undefined;
  if (!l1) return undefined;
  const subs = db.prepare(
    'SELECT l2_slug, l2_name, disease_count FROM categories WHERE l1_slug = ? ORDER BY l2_slug'
  ).all(slug) as { l2_slug: string; l2_name: string; disease_count: number }[];
  return {
    name: l1.l1_name, slug,
    subcategories: subs.map(s => ({
      name: s.l2_name, slug: s.l2_slug,
      diseaseCount: s.disease_count, diseases: [],
    })),
  };
}

export function getSubcategory(catSlug: string, subSlug: string): Subcategory | undefined {
  const db = getDb();
  const sub = db.prepare(
    'SELECT l2_name, disease_count FROM categories WHERE l1_slug = ? AND l2_slug = ?'
  ).get(catSlug, subSlug) as { l2_name: string; disease_count: number } | undefined;
  if (!sub) return undefined;
  const diseases = db.prepare(
    'SELECT name, slug FROM diseases WHERE category_l1 = (SELECT l1_name FROM categories WHERE l1_slug = ? LIMIT 1) AND category_l2 = ? ORDER BY name'
  ).all(catSlug, sub.l2_name) as { name: string; slug: string }[];
  return { name: sub.l2_name, slug: subSlug, diseaseCount: sub.disease_count, diseases };
}

export function getSubcategoryPaginated(
  catSlug: string, subSlug: string, page: number, pageSize: number
): { name: string; diseases: { name: string; slug: string; yibaoStatus: string; cureLasttime: string; curedProb: string; costMoney: string; symptom: string }[]; total: number } | null {
  const db = getDb();
  const sub = db.prepare(
    'SELECT l2_name, disease_count FROM categories WHERE l1_slug = ? AND l2_slug = ?'
  ).get(catSlug, subSlug) as { l2_name: string; disease_count: number } | undefined;
  if (!sub) return null;
  const offset = (page - 1) * pageSize;
  const rows = db.prepare(
    'SELECT name, slug, data FROM diseases WHERE category_l1 = (SELECT l1_name FROM categories WHERE l1_slug = ? LIMIT 1) AND category_l2 = ? ORDER BY name LIMIT ? OFFSET ?'
  ).all(catSlug, sub.l2_name, pageSize, offset) as { name: string; slug: string; data: string }[];
  const diseases = rows.map(row => {
    const data = JSON.parse(row.data);
    return {
      name: row.name,
      slug: row.slug,
      yibaoStatus: data.yibaoStatus || '',
      cureLasttime: data.cureLasttime || '',
      curedProb: data.curedProb || '',
      costMoney: data.costMoney || '',
      symptom: data.symptom || [],
    };
  });
  return { name: sub.l2_name, diseases, total: sub.disease_count };
}

export function getAllCategorySlugs() {
  return getDb().prepare(
    'SELECT DISTINCT l1_slug as category FROM categories'
  ).all() as { category: string }[];
}

export function getAllSubcategoryParams() {
  return getDb().prepare(
    'SELECT DISTINCT l1_slug as category, l2_slug as subcategory FROM categories'
  ).all() as { category: string; subcategory: string }[];
}

let _categories: Category[] | null = null;

export function getCategories(): Category[] {
  if (_categories) return _categories;
  const db = getDb();
  const rows = db.prepare(`
    SELECT c.l1_slug, c.l1_name, c.l2_slug, c.l2_name, c.disease_count
    FROM categories c
    ORDER BY c.l1_slug, c.l2_slug
  `).all() as {
    l1_slug: string; l1_name: string; l2_slug: string; l2_name: string;
    disease_count: number;
  }[];
  const catMap = new Map<string, Category>();
  for (const r of rows) {
    if (!catMap.has(r.l1_slug)) {
      catMap.set(r.l1_slug, { name: r.l1_name, slug: r.l1_slug, subcategories: [] });
    }
    catMap.get(r.l1_slug)!.subcategories.push({
      name: r.l2_name, slug: r.l2_slug, diseaseCount: r.disease_count, diseases: [],
    });
  }
  _categories = Array.from(catMap.values());
  return _categories;
}
