import Database from 'better-sqlite3';
import path from 'path';

function dbPath(): string {
  return process.env.USERS_DB_PATH || path.join(process.cwd(), 'data', 'users.db');
}

let _db: Database.Database | null = null;

function getUsersDb(): Database.Database {
  if (_db) return _db;
  _db = new Database(dbPath(), { readonly: false });
  _db.pragma('journal_mode = WAL');
  _db.pragma('foreign_keys = ON');
  _db.exec(`
    CREATE TABLE IF NOT EXISTS users (
      id INTEGER PRIMARY KEY AUTOINCREMENT,
      username TEXT UNIQUE NOT NULL,
      password_hash TEXT NOT NULL,
      created_at TEXT DEFAULT (datetime('now'))
    )
  `);
  return _db;
}

export interface User {
  id: number;
  username: string;
  password_hash: string;
  created_at: string;
}

export function createUser(
  username: string,
  passwordHash: string
): Omit<User, 'password_hash'> {
  const db = getUsersDb();
  try {
    const stmt = db.prepare(
      'INSERT INTO users (username, password_hash) VALUES (?, ?)'
    );
    const result = stmt.run(username, passwordHash);
    return {
      id: Number(result.lastInsertRowid),
      username,
      created_at: new Date().toISOString(),
    };
  } catch (err: unknown) {
    if (
      err instanceof Error &&
      'code' in err &&
      (err as { code: string }).code === 'SQLITE_CONSTRAINT'
    ) {
      throw new UsernameTakenError(username);
    }
    throw err;
  }
}

export class UsernameTakenError extends Error {
  constructor(public readonly username: string) {
    super(`用户名已存在: ${username}`);
    this.name = 'UsernameTakenError';
  }
}

export function findUserByUsername(
  username: string
): User | undefined {
  const db = getUsersDb();
  return db
    .prepare('SELECT * FROM users WHERE username = ?')
    .get(username) as User | undefined;
}

export function findUserById(
  id: number
): Omit<User, 'password_hash'> | undefined {
  const db = getUsersDb();
  const row = db
    .prepare('SELECT id, username, created_at FROM users WHERE id = ?')
    .get(id) as Omit<User, 'password_hash'> | undefined;
  return row;
}
