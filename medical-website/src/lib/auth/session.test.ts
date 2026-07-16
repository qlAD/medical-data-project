import { describe, it, expect, vi } from 'vitest';
import { encrypt, decrypt } from './session';

describe('session JWT encrypt/decrypt', () => {
  it('round-trips a session payload', async () => {
    const token = await encrypt({ userId: 7, username: 'alice' });
    const payload = await decrypt(token);
    expect(payload?.userId).toBe(7);
    expect(payload?.username).toBe('alice');
  });

  it('returns undefined for a missing token', async () => {
    expect(await decrypt(undefined)).toBeUndefined();
  });

  it('returns undefined for a malformed token', async () => {
    expect(await decrypt('not.a.jwt')).toBeUndefined();
  });

  it('returns undefined for a token signed with a different secret', async () => {
    const forged =
      'eyJhbGciOiJIUzI1NiJ9.eyJ1c2VySWQiOjEsInVzZXJuYW1lIjoieCJ9.bad-signature';
    expect(await decrypt(forged)).toBeUndefined();
  });
});

describe('JWT secret fail-fast', () => {
  it('throws at import when JWT_SECRET is unset', async () => {
    vi.resetModules();
    vi.stubEnv('JWT_SECRET', '');
    await expect(import('./session')).rejects.toThrow(/JWT_SECRET/);
    vi.unstubAllEnvs();
    vi.resetModules();
  });
});
