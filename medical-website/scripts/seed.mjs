import Database from 'better-sqlite3';
import fs from 'fs';
import path from 'path';
import { fileURLToPath } from 'url';

const __dirname = path.dirname(fileURLToPath(import.meta.url));
const PROJECT_DIR = path.resolve(__dirname, '..');
const DB_PATH = path.join(PROJECT_DIR, 'data', 'medical.db');

const SEED_DATA_DIR =
  process.env.SEED_DATA_DIR || path.join(PROJECT_DIR, 'data', 'src');
const DISEASES_PATH = path.join(SEED_DATA_DIR, 'diseases.json');
const DRUGS_PATH = path.join(SEED_DATA_DIR, 'drugs.json');
const HOSPITALS_PATH = path.join(SEED_DATA_DIR, 'hospitals.json');

function extractGenericName(drugDetail) {
  const match = drugDetail.match(/\(([^)]+)\)$/);
  return match ? match[1] : drugDetail;
}

console.log('=== Seed medical.db ===\n');

console.log('Loading JSON files...');
const diseases = JSON.parse(fs.readFileSync(DISEASES_PATH, 'utf-8'));
const drugs = JSON.parse(fs.readFileSync(DRUGS_PATH, 'utf-8'));
const hospitals = JSON.parse(fs.readFileSync(HOSPITALS_PATH, 'utf-8'));
console.log(`  diseases:  ${diseases.length.toLocaleString()} records`);
console.log(`  drugs:     ${drugs.length.toLocaleString()} records`);
console.log(`  hospitals: ${hospitals.length.toLocaleString()} records`);

console.log('\nBuilding drug name index...');
const drugNameToId = new Map();
const drugNameSet = new Set();
drugs.forEach((d, i) => {
  const name = d['注册名称'];
  if (!drugNameToId.has(name)) {
    drugNameToId.set(name, i + 1);
  }
  drugNameSet.add(name);
});
console.log(`  ${drugNameSet.size.toLocaleString()} unique registration names`);

if (fs.existsSync(DB_PATH)) {
  fs.unlinkSync(DB_PATH);
  console.log(`\nRemoved old ${DB_PATH}`);
}

const db = new Database(DB_PATH);
db.pragma('journal_mode = WAL');
db.pragma('synchronous = OFF');
db.pragma('cache_size = -64000');

console.log('\nCreating tables...');

db.exec(`
  CREATE TABLE categories (
    l1_slug TEXT, l1_name TEXT,
    l2_slug TEXT, l2_name TEXT,
    disease_count INTEGER,
    PRIMARY KEY (l1_slug, l2_slug)
  );

  CREATE TABLE diseases (
    slug TEXT PRIMARY KEY,
    name TEXT NOT NULL,
    category_l1 TEXT NOT NULL,
    category_l2 TEXT NOT NULL,
    data TEXT NOT NULL
  );
  CREATE INDEX idx_d_cat ON diseases(category_l1, category_l2);
  CREATE INDEX idx_d_name ON diseases(name);

  CREATE VIRTUAL TABLE search_idx USING fts5(
    name, category, symptoms, description
  );

  CREATE TABLE drugs (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    registration_name TEXT NOT NULL,
    brand_name TEXT,
    manufacturer TEXT,
    approval_number TEXT,
    dosage_form TEXT,
    specification TEXT,
    insurance_level TEXT,
    insurance_category TEXT,
    employee_copay TEXT,
    resident_copay TEXT,
    pack_unit TEXT,
    pack_count TEXT,
    dose_unit TEXT,
    drug_code TEXT,
    data_source TEXT
  );
  CREATE INDEX idx_drugs_name ON drugs(registration_name);
  CREATE INDEX idx_drugs_insurance ON drugs(insurance_level);

  CREATE VIRTUAL TABLE drugs_idx USING fts5(
    registration_name, brand_name, manufacturer, insurance_category
  );

  CREATE TABLE disease_drugs (
    disease_slug TEXT NOT NULL,
    drug_reg_name TEXT NOT NULL,
    drug_id INTEGER,
    relation_type TEXT NOT NULL CHECK(relation_type IN ('recommended','common','detailed')),
    PRIMARY KEY (disease_slug, drug_reg_name, relation_type)
  );
  CREATE INDEX idx_dd_disease ON disease_drugs(disease_slug);
  CREATE INDEX idx_dd_drug ON disease_drugs(drug_reg_name);

  CREATE TABLE hospitals (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    name TEXT NOT NULL,
    province_city TEXT NOT NULL,
    city_district TEXT NOT NULL,
    address TEXT,
    phone TEXT,
    level TEXT,
    hospital_type TEXT,
    key_departments TEXT,
    postal_code TEXT,
    website TEXT
  );
  CREATE INDEX idx_hosp_province ON hospitals(province_city);
  CREATE INDEX idx_hosp_district ON hospitals(city_district);

  CREATE VIRTUAL TABLE hospitals_idx USING fts5(
    name, province_city, city_district, key_departments
  );
`);

console.log('Tables created.\n');

console.log('Computing categories...');
const catMap = new Map();

for (const d of diseases) {
  const cat = d.category || [];
  const l1 = cat[1] || '未分类';
  const l2 = cat[2] || l1;
  const key = `${l1}|${l1}|${l2}|${l2}`;
  catMap.set(key, (catMap.get(key) || 0) + 1);
}

const insertCat = db.prepare(
  'INSERT INTO categories (l1_slug, l1_name, l2_slug, l2_name, disease_count) VALUES (?, ?, ?, ?, ?)'
);

db.transaction(() => {
  for (const [key, count] of catMap) {
    const [l1s, l1n, l2s, l2n] = key.split('|');
    insertCat.run(l1s, l1n, l2s, l2n, count);
  }
})();
console.log(`  ${catMap.size} categories inserted`);

console.log('\nInserting diseases...');
const insertDisease = db.prepare(
  'INSERT INTO diseases (slug, name, category_l1, category_l2, data) VALUES (?, ?, ?, ?, ?)'
);
const insertFTS = db.prepare(
  'INSERT INTO search_idx (name, category, symptoms, description) VALUES (?, ?, ?, ?)'
);
const insertDD = db.prepare(
  'INSERT OR IGNORE INTO disease_drugs (disease_slug, drug_reg_name, drug_id, relation_type) VALUES (?, ?, ?, ?)'
);

let matchedDrugRefs = 0;
let totalDrugRefs = 0;
const usedSlugs = new Set();

db.transaction(() => {
  for (const d of diseases) {
    const cat = d.category || [];
    const l1 = cat[1] || '未分类';
    const l2 = cat[2] || l1;

    let slug = d.name;
    if (usedSlugs.has(slug)) {
      const oid = d._id?.['$oid'] || '';
      slug = `${slug}_${oid.slice(-6)}`;
    }
    usedSlugs.add(slug);

    const dataObj = {
      name: d.name, slug,
      desc: d.desc || '', cause: d.cause || '', prevent: d.prevent || '',
      symptom: d.symptom || [],
      cureDepartment: d.cure_department || [],
      cureWay: d.cure_way || [],
      cureLasttime: d.cure_lasttime || '',
      curedProb: d.cured_prob || '',
      costMoney: d.cost_money || '',
      check: d.check || [],
      recommandDrug: d.recommand_drug || [],
      acompany: d.acompany || [],
      yibaoStatus: d.yibao_status || '',
      getProb: d.get_prob || '',
      getWay: d.get_way || '',
      easyGet: d.easy_get || '',
      commonDrug: d.common_drug || [],
      doEat: d.do_eat || [],
      notEat: d.not_eat || [],
      recommandEat: d.recommand_eat || [],
    };

    insertDisease.run(slug, d.name, l1, l2, JSON.stringify(dataObj));

    const catStr = cat.join(' ');
    const symptomsStr = (d.symptom || []).join(' ');
    insertFTS.run(d.name, catStr, symptomsStr, d.desc || '');

    const relTypes = [
      { key: 'recommand_drug', type: 'recommended' },
      { key: 'common_drug', type: 'common' },
      { key: 'drug_detail', type: 'detailed' },
    ];

    for (const { key, type } of relTypes) {
      for (const item of (d[key] || [])) {
        totalDrugRefs++;
        const matchName = type === 'detailed' ? extractGenericName(item) : item;
        const drugId = drugNameToId.get(matchName) || null;
        if (drugId) matchedDrugRefs++;
        insertDD.run(slug, matchName, drugId, type);
      }
    }
  }
})();

console.log(`  ${usedSlugs.size.toLocaleString()} diseases inserted`);
console.log(`  ${matchedDrugRefs.toLocaleString()} / ${totalDrugRefs.toLocaleString()} drug refs matched (${(matchedDrugRefs / totalDrugRefs * 100).toFixed(1)}%)`);

console.log('\nInserting drugs...');
const insertDrug = db.prepare(`
  INSERT INTO drugs (registration_name, brand_name, manufacturer, approval_number,
    dosage_form, specification, insurance_level, insurance_category,
    employee_copay, resident_copay, pack_unit, pack_count, dose_unit,
    drug_code, data_source)
  VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
`);
const insertDrugFTS = db.prepare(
  'INSERT INTO drugs_idx (registration_name, brand_name, manufacturer, insurance_category) VALUES (?, ?, ?, ?)'
);

db.transaction(() => {
  for (const d of drugs) {
    insertDrug.run(
      d['注册名称'] || '', d['商品名称'] || '', d['药品企业'] || '',
      d['批准文号'] || '', d['注册剂型'] || '', d['注册规格'] || '',
      d['医保目录等级'] || '', d['国家医保药品目录'] || '',
      d['职工首付比例'] || '', d['居民首付比例'] || '',
      d['最小包装单位'] || '', d['最小包装数量'] || '',
      d['最小剂量单位'] || '', d['药品代码'] || '', d['数据来源'] || ''
    );
    insertDrugFTS.run(
      d['注册名称'] || '', d['商品名称'] || '',
      d['药品企业'] || '', d['国家医保药品目录'] || ''
    );
  }
})();
console.log(`  ${drugs.length.toLocaleString()} drugs inserted`);

console.log('\nInserting hospitals...');
const insertHospital = db.prepare(`
  INSERT INTO hospitals (name, province_city, city_district, address, phone,
    level, hospital_type, key_departments, postal_code, website)
  VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
`);
const insertHospFTS = db.prepare(
  'INSERT INTO hospitals_idx (name, province_city, city_district, key_departments) VALUES (?, ?, ?, ?)'
);

db.transaction(() => {
  for (const h of hospitals) {
    const deptJson = JSON.stringify(h.key_departments || []);
    insertHospital.run(
      h.hospital_name || '', h.province_city || '', h.city_district || '',
      h.address || '', h.phone || '', h.level || '', h.hospital_type || '',
      deptJson, h.postal_code || '', h.website || ''
    );
    insertHospFTS.run(
      h.hospital_name || '', h.province_city || '',
      h.city_district || '', (h.key_departments || []).join(' ')
    );
  }
})();
console.log(`  ${hospitals.length.toLocaleString()} hospitals inserted`);

console.log('\n=== Verification ===');
const tables = ['categories', 'diseases', 'search_idx', 'drugs', 'drugs_idx', 'disease_drugs', 'hospitals', 'hospitals_idx'];
for (const t of tables) {
  const count = db.prepare(`SELECT COUNT(*) as c FROM ${t}`).get().c;
  console.log(`  ${t.padEnd(18)} ${count.toLocaleString()}`);
}

db.close();

const sizeMB = (fs.statSync(DB_PATH).size / (1024 * 1024)).toFixed(1);
console.log(`\nDatabase size: ${sizeMB} MB`);
console.log('Done!');
