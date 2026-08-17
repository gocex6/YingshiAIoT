import { useEffect, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { systemApi } from '../lib/api';
import type { AuditLogApi, MessageTemplateApi, PermissionApi, RoleApi, SystemUser } from '../types';
import { ErrorBanner, Panel, SectionTitle, Tabs, Toolbar } from '../components/ui';
import UsersSection from './settings/UsersSection';
import RolesSection from './settings/RolesSection';
import TemplatesSection from './settings/TemplatesSection';
import LogsSection from './settings/LogsSection';

type Section = 'users' | 'roles' | 'templates' | 'logs';

const sectionItems = [
  { key: 'users', label: '用户管理' },
  { key: 'roles', label: '角色权限' },
  { key: 'templates', label: '消息模板' },
  { key: 'logs', label: '操作日志' },
] satisfies { key: Section; label: string }[];

export default function SettingsPage() {
  const navigate = useNavigate();
  const params = useParams();
  const section = (params.section as Section) || 'users';

  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [users, setUsers] = useState<SystemUser[]>([]);
  const [roles, setRoles] = useState<RoleApi[]>([]);
  const [permissions, setPermissions] = useState<PermissionApi[]>([]);
  const [templates, setTemplates] = useState<MessageTemplateApi[]>([]);
  const [logs, setLogs] = useState<AuditLogApi[]>([]);

  const load = async () => {
    setError('');
    try {
      const [u, r, p, t, l] = await Promise.all([
        systemApi.users(), systemApi.roles(), systemApi.permissions(),
        systemApi.templates(), systemApi.logs(),
      ]);
      setUsers(u); setRoles(r); setPermissions(p); setTemplates(t); setLogs(l);
    } catch (e) {
      setError((e as Error).message);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { void load(); }, []);

  return (
    <div className="space-y-5">
      <Toolbar>
        <SectionTitle title="系统设置" desc="统一维护用户、角色权限、消息模板和系统审计。" />
        <div className="ml-auto">
          <Tabs value={section} onChange={(value) => navigate(`/settings/${value}`)} items={sectionItems} />
        </div>
      </Toolbar>
      <ErrorBanner message={error} />
      {loading ? (
        <Panel className="p-12 text-center text-sm text-slate-400">正在加载系统设置数据...</Panel>
      ) : (
        <>
          {section === 'users' && <UsersSection users={users} roles={roles} onReload={load} />}
          {section === 'roles' && <RolesSection roles={roles} permissions={permissions} onReload={load} />}
          {section === 'templates' && <TemplatesSection templates={templates} onReload={load} />}
          {section === 'logs' && <LogsSection logs={logs} />}
        </>
      )}
    </div>
  );
}
