import { NextRequest, NextResponse } from 'next/server';
import bcrypt from 'bcryptjs';
import { createUser, findUserByUsername, UsernameTakenError } from '@/lib/auth/db';
import { createSession } from '@/lib/auth/session';

const SALT_ROUNDS = 12;

export async function POST(request: NextRequest) {
  try {
    const { username, password } = await request.json();

    if (!username || typeof username !== 'string') {
      return NextResponse.json(
        { error: '请提供用户名' },
        { status: 400 }
      );
    }
    if (username.length < 2 || username.length > 20) {
      return NextResponse.json(
        { error: '用户名长度需在 2-20 个字符之间' },
        { status: 400 }
      );
    }
    if (!password || typeof password !== 'string' || password.length < 6) {
      return NextResponse.json(
        { error: '密码长度不能少于 6 位' },
        { status: 400 }
      );
    }

    const existing = findUserByUsername(username);
    if (existing) {
      return NextResponse.json(
        { error: '该用户名已被注册' },
        { status: 409 }
      );
    }

    const passwordHash = await bcrypt.hash(password, SALT_ROUNDS);
    let user;
    try {
      user = createUser(username, passwordHash);
    } catch (e) {
      if (e instanceof UsernameTakenError) {
        return NextResponse.json(
          { error: '该用户名已被注册' },
          { status: 409 }
        );
      }
      throw e;
    }

    await createSession(user.id, user.username);

    return NextResponse.json({
      success: true,
      user: { id: user.id, username: user.username },
    });
  } catch {
    return NextResponse.json(
      { error: '服务器内部错误' },
      { status: 500 }
    );
  }
}
