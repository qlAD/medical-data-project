'use client';

import { useState, useEffect } from 'react';
import Link from 'next/link';
import { useRouter } from 'next/navigation';

export default function AuthNav() {
  const router = useRouter();
  const [user, setUser] = useState<{ id: number; username: string } | null>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetch('/api/auth/me')
      .then((res) => res.json())
      .then((data) => setUser(data.user))
      .finally(() => setLoading(false));
  }, []);

  async function handleLogout() {
    await fetch('/api/auth/logout', { method: 'POST' });
    setUser(null);
    router.push('/');
    router.refresh();
  }

  if (loading) {
    return <span className="text-xs text-academic-muted">...</span>;
  }

  if (user) {
    return (
      <div className="flex items-center gap-3 text-xs">
        <Link href="/profile" className="text-academic-gray hover:text-academic-primary transition-colors">
          {user.username}
        </Link>
        <button onClick={handleLogout} className="text-academic-muted hover:text-academic-gray transition-colors">
          退出
        </button>
      </div>
    );
  }

  return (
    <div className="flex items-center gap-3 text-xs">
      <Link href="/login" className="text-academic-gray hover:text-academic-primary transition-colors">
        登录
      </Link>
      <Link href="/register" className="text-academic-gray hover:text-academic-primary transition-colors">
        注册
      </Link>
    </div>
  );
}