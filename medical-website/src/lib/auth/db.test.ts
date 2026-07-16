import { describe, it, expect, beforeAll, afterAll } from 'vitest';
import { mkdtempSync, rmSync } from 'fs';
import { tmpdir } from 'os';
import path from 'path';
import { createUser, findUserByUsername, findUserById } from './db';

let dir: string;

beforeAll(() => {
  dir = mkdtempSync(path.join(tmpdir(), 'users-test-'));
  process.env.USERS_DB_PATH = path.join(dir, 'users.db');
});

afterAll(() => {
  rmSync(dir, { recursive: true, force: true });
  delete process.env.USERS_DB_PATH;
});

describe('users db', () => {
  it('creates a user and finds it by username (with hash)', () => {
    const created = createUser('alice', 'hash-abc');
    expect(created.id).toBeGreaterThan(0);
    expect(created.username).toBe('alice');
    expect('password_hash' in created).toBe(false);

    const found = findUserByUsername('alice');
    expect(found?.username).toBe('alice');
    expect(found?.password_hash).toBe('hash-abc');
  });

  it('finds a user by id without the password hash', () => {
    const created = createUser('bob', 'hash-def');
    const byId = findUserById(created.id);
    expect(byId?.username).toBe('bob');
    expect('password_hash' in (byId ?? {})).toBe(false);
  });

  it('returns undefined for an unknown username', () => {
    expect(findUserByUsername('nobody')).toBeUndefined();
  });

  it('throws on a duplicate username (UNIQUE constraint)', () => {
    createUser('carol', 'hash-1');
    expect(() => createUser('carol', 'hash-2')).toThrow();
  });
});
