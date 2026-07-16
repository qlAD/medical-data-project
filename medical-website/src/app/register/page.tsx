import { RegisterForm } from '@/components/AuthForms';
import Link from 'next/link';

export default function RegisterPage() {
  return (
    <div className="max-w-md mx-auto px-6 py-20">
      <div className="text-center mb-10">
        <Link href="/" className="text-lg font-bold text-academic-primary tracking-tight">
          医知网
        </Link>
      </div>
      <div className="bg-white border border-slate-200 p-8">
        <h1 className="text-xl font-bold mb-8 text-center text-academic-primary">注册</h1>
        <RegisterForm />
      </div>
      <p className="text-xs text-academic-muted text-center mt-6">
        已有账号？{' '}
        <Link href="/login" className="text-academic-secondary hover:underline">
          立即登录
        </Link>
      </p>
    </div>
  );
}
