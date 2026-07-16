'use client';

import { useRouter } from 'next/navigation';

export default function LogoutButton() {
  const router = useRouter();

  async function handleLogout() {
    await fetch('/api/auth/logout', { method: 'POST' });
    router.push('/');
    router.refresh();
  }

  return (
    <button
      onClick={handleLogout}
      className="text-sm text-red-600 hover:text-red-800 border border-red-200 px-4 py-2 hover:bg-red-50 transition-colors"
    >
      退出登录
    </button>
  );
}
