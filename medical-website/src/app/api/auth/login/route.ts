import { NextRequest, NextResponse } from 'next/server';
import bcrypt from 'bcryptjs';
import { findUserByUsername } from '@/lib/auth/db';
import { createSession } from '@/lib/auth/session';

export async function POST(request: NextRequest) {
  try {
    const { username, password } = await request.json();
    if (!username || !password) {
      return NextResponse.json({ error: '请提供用户名和密码' }, { status: 400 });
    }
    const user = findUserByUsername(username);
    const hash = user?.password_hash ?? '$2a$12$00000000000000000000000000000000000000000000000000000';
    const valid = await bcrypt.compare(password, hash);
    if (!user || !valid) {
      return NextResponse.json({ error: '用户名或密码错误' }, { status: 401 });
    }
    await createSession(user.id, user.username);
    return NextResponse.json({ success: true, user: { id: user.id, username: user.username } });
  } catch {
    return NextResponse.json({ error: '服务器内部错误' }, { status: 500 });
  }
}
