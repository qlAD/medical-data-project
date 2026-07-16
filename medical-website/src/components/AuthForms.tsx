'use client';

import { useState, useEffect, useRef, FormEvent } from 'react';
import { useRouter } from 'next/navigation';

interface LoginFormProps {
  redirectTo?: string;
}

export function LoginForm({ redirectTo = '/profile' }: LoginFormProps) {
  const router = useRouter();
  const formRef = useRef<HTMLFormElement>(null);
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    formRef.current?.setAttribute('data-hydrated', 'true');
  }, []);

  async function handleSubmit(e: FormEvent) {
    e.preventDefault();
    setError('');
    setLoading(true);
    try {
      const res = await fetch('/api/auth/login', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ username, password }),
      });
      const data = await res.json();
      if (!res.ok) { setError(data.error || '登录失败'); return; }
      router.push(redirectTo);
      router.refresh();
    } catch {
      setError('网络错误，请稍后重试');
    } finally {
      setLoading(false);
    }
  }

  return (
    <form ref={formRef} onSubmit={handleSubmit} className="space-y-4">
      {error && (
        <div className="text-sm text-red-700 bg-red-50 border border-red-200 px-3 py-2">{error}</div>
      )}
      <div>
        <label htmlFor="login-username" className="block text-sm font-medium text-academic-gray mb-1">用户名</label>
        <input id="login-username" type="text" value={username} onChange={(e) => setUsername(e.target.value)}
          required className="w-full px-3 py-2 border border-slate-200 text-sm focus:outline-none focus:border-academic-accent" placeholder="请输入用户名" />
      </div>
      <div>
        <label htmlFor="login-password" className="block text-sm font-medium text-academic-gray mb-1">密码</label>
        <input id="login-password" type="password" value={password} onChange={(e) => setPassword(e.target.value)}
          required className="w-full px-3 py-2 border border-slate-200 text-sm focus:outline-none focus:border-academic-accent" placeholder="请输入密码" />
      </div>
      <button type="submit" disabled={loading}
        className="w-full py-2 bg-academic-primary text-white text-sm font-medium hover:bg-academic-secondary disabled:opacity-50 transition-colors">
        {loading ? '登录中...' : '登录'}
      </button>
    </form>
  );
}

export function RegisterForm() {
  const router = useRouter();
  const formRef = useRef<HTMLFormElement>(null);
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [confirmPassword, setConfirmPassword] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    formRef.current?.setAttribute('data-hydrated', 'true');
  }, []);

  async function handleSubmit(e: FormEvent) {
    e.preventDefault();
    setError('');
    if (password !== confirmPassword) { setError('两次输入的密码不一致'); return; }
    if (password.length < 6) { setError('密码长度不能少于 6 位'); return; }
    setLoading(true);
    try {
      const res = await fetch('/api/auth/register', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ username, password }),
      });
      const data = await res.json();
      if (!res.ok) { setError(data.error || '注册失败'); return; }
      router.push('/profile');
      router.refresh();
    } catch {
      setError('网络错误，请稍后重试');
    } finally {
      setLoading(false);
    }
  }

  return (
    <form ref={formRef} onSubmit={handleSubmit} className="space-y-4">
      {error && (
        <div className="text-sm text-red-700 bg-red-50 border border-red-200 px-3 py-2">{error}</div>
      )}
      <div>
        <label htmlFor="reg-username" className="block text-sm font-medium text-academic-gray mb-1">用户名</label>
        <input id="reg-username" type="text" value={username} onChange={(e) => setUsername(e.target.value)}
          required minLength={2} maxLength={20}
          className="w-full px-3 py-2 border border-slate-200 text-sm focus:outline-none focus:border-academic-accent" placeholder="2-20 个字符" />
      </div>
      <div>
        <label htmlFor="reg-password" className="block text-sm font-medium text-academic-gray mb-1">密码</label>
        <input id="reg-password" type="password" value={password} onChange={(e) => setPassword(e.target.value)}
          required minLength={6}
          className="w-full px-3 py-2 border border-slate-200 text-sm focus:outline-none focus:border-academic-accent" placeholder="至少 6 位" />
      </div>
      <div>
        <label htmlFor="reg-confirm" className="block text-sm font-medium text-academic-gray mb-1">确认密码</label>
        <input id="reg-confirm" type="password" value={confirmPassword} onChange={(e) => setConfirmPassword(e.target.value)}
          required minLength={6}
          className="w-full px-3 py-2 border border-slate-200 text-sm focus:outline-none focus:border-academic-accent" placeholder="再次输入密码" />
      </div>
      <button type="submit" disabled={loading}
        className="w-full py-2 bg-academic-primary text-white text-sm font-medium hover:bg-academic-secondary disabled:opacity-50 transition-colors">
        {loading ? '注册中...' : '注册'}
      </button>
    </form>
  );
}