import { getDb, PAGE_SIZE } from './db';
import type { Hospital, HospitalRow, HospitalSearchEntry } from './types';

function mapHospital(row: HospitalRow): Hospital {
  return {
    id: row.id,
    name: row.name,
    provinceCity: row.province_city,
    cityDistrict: row.city_district,
    address: row.address,
    phone: row.phone,
    level: row.level,
    hospitalType: row.hospital_type,
    keyDepartments: JSON.parse(row.key_departments || '[]'),
    postalCode: row.postal_code,
    website: row.website,
  };
}

export function getHospital(id: number): Hospital | null {
  const row = getDb().prepare('SELECT * FROM hospitals WHERE id = ?').get(id) as HospitalRow | undefined;
  return row ? mapHospital(row) : null;
}

export function searchHospitals(query: string, limit = 30): HospitalSearchEntry[] {
  const db = getDb();
  const safe = query.replace(/[^\w\s一-鿿]/g, '').trim();
  if (!safe) return [];
  const ftsQuery = safe.split(/\s+/).map(w => `"${w}"`).join(' OR ');
  return db.prepare(`
    SELECT h.id, h.name, h.province_city as province, h.level, h.hospital_type as type
    FROM hospitals_idx hi JOIN hospitals h ON h.rowid = hi.rowid
    WHERE hospitals_idx MATCH ? ORDER BY rank LIMIT ?
  `).all(ftsQuery, limit) as HospitalSearchEntry[];
}

export function getProvinces(): { province: string; count: number }[] {
  return getDb().prepare(`
    SELECT province_city as province, COUNT(*) as count
    FROM hospitals GROUP BY province_city ORDER BY count DESC
  `).all() as { province: string; count: number }[];
}

export function getDistricts(province: string): { district: string; count: number }[] {
  return getDb().prepare(`
    SELECT city_district as district, COUNT(*) as count
    FROM hospitals WHERE province_city = ? GROUP BY city_district ORDER BY count DESC
  `).all(province) as { district: string; count: number }[];
}

export function getHospitalsByDistrict(
  province: string, district: string, page: number, pageSize: number = PAGE_SIZE
): { hospitals: Hospital[]; total: number } {
  const db = getDb();
  const total = (db.prepare(
    'SELECT COUNT(*) as c FROM hospitals WHERE province_city = ? AND city_district = ?'
  ).get(province, district) as { c: number }).c;
  const offset = (page - 1) * pageSize;
  const rows = db.prepare(
    'SELECT * FROM hospitals WHERE province_city = ? AND city_district = ? ORDER BY name LIMIT ? OFFSET ?'
  ).all(province, district, pageSize, offset) as HospitalRow[];
  return { hospitals: rows.map(mapHospital), total };
}

export function getAllHospitalIds() {
  return getDb().prepare('SELECT id FROM hospitals ORDER BY id').all() as { id: number }[];
}

export function getHospitalCount(): number {
  return (getDb().prepare('SELECT COUNT(*) as c FROM hospitals').get() as { c: number }).c;
}
