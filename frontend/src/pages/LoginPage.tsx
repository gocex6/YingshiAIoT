import { useState } from 'react';
import { ShieldCheck } from 'lucide-react';
import { authApi } from '../lib/api';
import { clearAuthStorage, TOKEN_KEY, USER_KEY } from '../lib/runtime';
import type { AuthUser } from '../types';
import { Button, ErrorBanner, Field, Input, Panel } from '../components/ui';

export default function LoginPage({ onLogin }: { onLogin: (token: string, user: AuthUser) => void }) {
  const [username, setUsername] = useState('admin');
  const [password, setPassword] = useState('');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  const submit = async (event: React.FormEvent) => {
    event.preventDefault();
    if (!username.trim() || !password) {
      setError('请输入账号和密码。');
      return;
    }

    setLoading(true);
    setError('');
    try {
      const response = await authApi.login(username.trim(), password);
      localStorage.setItem(TOKEN_KEY, response.token);
      localStorage.setItem(USER_KEY, JSON.stringify(response.user));
      const currentUser = await authApi.me();
      localStorage.setItem(USER_KEY, JSON.stringify(currentUser));
      onLogin(response.token, currentUser);
    } catch (requestError) {
      clearAuthStorage();
      setError((requestError as Error).message);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="grid min-h-screen grid-cols-[1.05fr_0.95fr] bg-[#F5F7FA]">
      <div className="flex items-center justify-center p-12">
        <Panel className="w-full max-w-md p-8">
          <div className="flex items-center gap-3 text-[#1F4E79]">
            <ShieldCheck size={30} />
            <span className="text-xl font-bold">智慧工地安全生产 AIoT 监管系统</span>
          </div>
          <p className="mt-3 text-sm leading-6 text-slate-500">
            统一管理萤石设备、视频预览、AI 事件、告警闭环和工地安全数据看板。
          </p>
          <div className="mt-4 rounded-lg border border-[#D9E2EC] bg-[#F8FAFC] px-4 py-3 text-xs leading-6 text-slate-600">
            本地开发默认账号：<span className="font-semibold text-slate-900">admin / admin123</span>
            <br />
            该账号仅用于本地开发和演示，生产环境必须替换默认密码或移除种子账号。
          </div>
          <form onSubmit={submit} className="mt-8 space-y-4">
            <Field label="账号">
              <Input value={username} onChange={(event) => setUsername(event.target.value)} />
            </Field>
            <Field label="密码">
              <Input type="password" value={password} onChange={(event) => setPassword(event.target.value)} />
            </Field>
            <ErrorBanner message={error} />
            <Button type="submit" disabled={loading} className="w-full">
              {loading ? '登录中...' : '登录'}
            </Button>
          </form>
        </Panel>
      </div>
      <div className="flex flex-col justify-center bg-[#102A43] p-12 text-white">
        <h1 className="text-4xl font-bold leading-tight">Web 管理后台</h1>
        <p className="mt-4 max-w-lg text-sm leading-7 text-slate-200">
          面向智慧工地监管场景，统一承载设备接入、实时视频、AI 识别、告警联动、处置追踪和系统审计。
        </p>
        <div className="mt-8 grid gap-4">
          {[
            '萤石设备与通道同步',
            '实时预览与历史回放',
            'AI 规则配置与告警分派',
            '站内消息、操作日志与数据看板',
          ].map((item) => (
            <div key={item} className="rounded-lg border border-white/10 bg-white/10 p-4 text-sm">
              {item}
            </div>
          ))}
        </div>
      </div>
    </div>
  );
}
