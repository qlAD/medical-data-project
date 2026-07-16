import { getDb, PAGE_SIZE } from './db';
import type { Drug, DrugRow, DrugSearchEntry } from './types';

function mapDrug(row: DrugRow): Drug {
  return {
    id: row.id,
    registrationName: row.registration_name,
    brandName: row.brand_name,
    manufacturer: row.manufacturer,
    approvalNumber: row.approval_number,
    dosageForm: row.dosage_form,
    specification: row.specification,
    insuranceLevel: row.insurance_level,
    insuranceCategory: row.insurance_category,
    employeeCopay: row.employee_copay,
    residentCopay: row.resident_copay,
    packUnit: row.pack_unit,
    packCount: row.pack_count,
    doseUnit: row.dose_unit,
    drugCode: row.drug_code,
    dataSource: row.data_source,
  };
}

export function getDrug(id: number): Drug | null {
  const row = getDb().prepare('SELECT * FROM drugs WHERE id = ?').get(id) as DrugRow | undefined;
  return row ? mapDrug(row) : null;
}

export function getDrugsForDisease(slug: string): Drug[] {
  const rows = getDb().prepare(`
    SELECT DISTINCT d.* FROM drugs d
    JOIN disease_drugs dd ON dd.drug_id = d.id
    WHERE dd.disease_slug = ? AND dd.drug_id IS NOT NULL
    ORDER BY d.registration_name LIMIT 50
  `).all(slug) as DrugRow[];
  return rows.map(mapDrug);
}

export function getDiseasesForDrug(drugId: number): { name: string; slug: string }[] {
  return getDb().prepare(`
    SELECT DISTINCT d.name, d.slug
    FROM diseases d
    JOIN disease_drugs dd ON dd.disease_slug = d.slug
    WHERE dd.drug_id = ?
    ORDER BY d.name LIMIT 30
  `).all(drugId) as { name: string; slug: string }[];
}

export function searchDrugs(query: string, limit = 30): DrugSearchEntry[] {
  const db = getDb();
  const safe = query.replace(/[^\w\s一-鿿]/g, '').trim();
  if (!safe) return [];
  const ftsQuery = safe.split(/\s+/).map(w => `"${w}"`).join(' OR ');
  return db.prepare(`
    SELECT d.id, d.registration_name as name, d.manufacturer, d.insurance_level as insuranceLevel
    FROM drugs_idx di JOIN drugs d ON d.rowid = di.rowid
    WHERE drugs_idx MATCH ? ORDER BY rank LIMIT ?
  `).all(ftsQuery, limit) as DrugSearchEntry[];
}

export function getDrugsPaginated(page: number, pageSize: number = PAGE_SIZE):
  { drugs: Drug[]; total: number } {
  const db = getDb();
  const total = (db.prepare('SELECT COUNT(*) as c FROM drugs').get() as { c: number }).c;
  const offset = (page - 1) * pageSize;
  const rows = db.prepare(
    'SELECT * FROM drugs ORDER BY registration_name LIMIT ? OFFSET ?'
  ).all(pageSize, offset) as DrugRow[];
  return { drugs: rows.map(mapDrug), total };
}

export function getAllDrugIds() {
  return getDb().prepare('SELECT id FROM drugs ORDER BY id').all() as { id: number }[];
}

export function getDrugsByInsurance(level: string, page: number, pageSize: number = PAGE_SIZE):
  { drugs: Drug[]; total: number } {
  const db = getDb();
  const total = (db.prepare(
    'SELECT COUNT(*) as c FROM drugs WHERE insurance_level = ?'
  ).get(level) as { c: number }).c;
  const offset = (page - 1) * pageSize;
  const rows = db.prepare(
    'SELECT * FROM drugs WHERE insurance_level = ? ORDER BY registration_name LIMIT ? OFFSET ?'
  ).all(level, pageSize, offset) as DrugRow[];
  return { drugs: rows.map(mapDrug), total };
}

export function getDrugCount(): number {
  return (getDb().prepare('SELECT COUNT(*) as c FROM drugs').get() as { c: number }).c;
}
