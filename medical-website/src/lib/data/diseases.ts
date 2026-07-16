import { getDb } from './db';
import { getCategory } from './categories';
import type { Category, Disease, SearchEntry, Subcategory } from './types';

export function getDisease(slug: string): Disease | null {
  const db = getDb();
  const row = db.prepare('SELECT data FROM diseases WHERE slug=?').get(slug) as { data: string } | undefined;
  if (!row) return null;
  return JSON.parse(row.data) as Disease;
}

export function searchDiseases(query: string, limit = 50): SearchEntry[] {
  const db = getDb();
  const safe = query.replace(/[^\w\s一-鿿]/g, '').trim();
  if (!safe) return [];
  const ftsQuery = safe.split(/\s+/).map(w => `"${w}"`).join(' OR ');
  return db.prepare(`
    SELECT s.name, d.slug, s.category,
           SUBSTR(s.symptoms, 1, 200) as symptoms,
           SUBSTR(s.description, 1, 150) as desc
    FROM search_idx s JOIN diseases d ON d.name = s.name
    WHERE search_idx MATCH ? ORDER BY rank LIMIT ?
  `).all(ftsQuery, limit) as SearchEntry[];
}

export function findDiseaseCategories(slug: string): { category: Category; subcategory: Subcategory } | null {
  const row = getDb().prepare(
    'SELECT category_l1, category_l2 FROM diseases WHERE slug=?'
  ).get(slug) as { category_l1: string; category_l2: string } | undefined;
  if (!row) return null;
  const cat = getCategory(row.category_l1);
  const sub = cat?.subcategories.find(s => s.name === row.category_l2);
  return cat && sub ? { category: cat, subcategory: sub } : null;
}

export function getAllDiseaseSlugs() {
  return getDb().prepare('SELECT slug FROM diseases ORDER BY name').all() as { slug: string }[];
}

export function getDiseaseCount(): number {
  return (getDb().prepare('SELECT COUNT(*) as c FROM diseases').get() as { c: number }).c;
}
