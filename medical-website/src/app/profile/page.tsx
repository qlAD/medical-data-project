import { getSession } from '@/lib/auth/session';
import { findUserById } from '@/lib/auth/db';
import { redirect } from 'next/navigation';
import LogoutButton from './LogoutButton';
import Link from 'next/link';

export default async function ProfilePage() {
  const session = await getSession();
  if (!session) redirect('/login?redirect=/profile');

  const user = findUserById(session.userId);
  if (!user) redirect('/login');

  return (
    <div className="max-w-md mx-auto px-6 py-20">
      <div className="text-center mb-10">
        <Link href="/" className="text-lg font-bold text-academic-primary tracking-tight">
          医知网
        </Link>
      </div>
      <div className="bg-white border border-slate-200 p-8">
        <h1 className="text-xl font-bold mb-8 text-center text-academic-primary">个人中心</h1>
        <div className="space-y-4">
          <div>
            <span className="text-xs text-academic-muted">用户名</span>
            <p className="text-sm font-medium text-academic-gray mt-0.5">{user.username}</p>
          </div>
          <div>
            <span className="text-xs text-academic-muted">用户 ID</span>
            <p className="text-sm font-medium text-academic-gray mt-0.5">{user.id}</p>
          </div>
          <div>
            <span className="text-xs text-academic-muted">注册时间</span>
            <p className="text-sm font-medium text-academic-gray mt-0.5">{user.created_at}</p>
          </div>
        </div>
        <div className="mt-8 pt-6 border-t border-slate-200">
          <LogoutButton />
        </div>
      </div>
    </div>
  );
}
