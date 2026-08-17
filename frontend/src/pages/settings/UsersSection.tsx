import { useState } from 'react';
import { Save } from 'lucide-react';
import { systemApi } from '../../lib/api';
import { statusName, statusTone } from '../../lib/runtime';
import type { RoleApi, SystemUser } from '../../types';
import { Button, DataTable, Field, Input, Panel, SectionTitle, Select, Tag } from '../../components/ui';

interface Props {
  users: SystemUser[];
  roles: RoleApi[];
  onReload: () => void;
}

export default function UsersSection({ users, roles, onReload }: Props) {
  const [editingId, setEditingId] = useState<number | null>(null);
  const [form, setForm] = useState({ username: '', password: '', displayName: '', phone: '', email: '', userType: 'ADMIN', status: 'ACTIVE', roleCodes: [] as string[] });

  const reset = () => {
    setEditingId(null);
    setForm({ username: '', password: '', displayName: '', phone: '', email: '', userType: 'ADMIN', status: 'ACTIVE', roleCodes: [] });
  };

  const submit = async () => {
    if (editingId) {
      await systemApi.updateUser(editingId, form);
    } else {
      await systemApi.createUser(form);
    }
    reset();
    onReload();
  };

  return (
    <>
      <Panel className="p-5">
        <SectionTitle title={editingId ? '编辑用户' : '新增用户'} />
        <div className="mt-4 grid grid-cols-4 gap-4">
          <Field label="用户名"><Input value={form.username} onChange={(e) => setForm((p) => ({ ...p, username: e.target.value }))} /></Field>
          <Field label="密码"><Input type="password" value={form.password} onChange={(e) => setForm((p) => ({ ...p, password: e.target.value }))} /></Field>
          <Field label="显示名"><Input value={form.displayName} onChange={(e) => setForm((p) => ({ ...p, displayName: e.target.value }))} /></Field>
          <Field label="用户类型"><Input value={form.userType} onChange={(e) => setForm((p) => ({ ...p, userType: e.target.value }))} /></Field>
          <Field label="手机号"><Input value={form.phone} onChange={(e) => setForm((p) => ({ ...p, phone: e.target.value }))} /></Field>
          <Field label="邮箱"><Input value={form.email} onChange={(e) => setForm((p) => ({ ...p, email: e.target.value }))} /></Field>
          <Field label="状态">
            <Select value={form.status} onChange={(e) => setForm((p) => ({ ...p, status: e.target.value }))}>
              <option value="ACTIVE">启用</option>
              <option value="INACTIVE">停用</option>
            </Select>
          </Field>
          <Field label="角色">
            <div className="grid max-h-40 grid-cols-2 gap-2 overflow-auto rounded-md border border-slate-200 p-3">
              {roles.map((role) => (
                <label key={role.id} className="flex items-center gap-2 text-sm text-slate-600">
                  <input
                    type="checkbox"
                    checked={form.roleCodes.includes(role.roleCode)}
                    onChange={(e) =>
                      setForm((p) => ({
                        ...p,
                        roleCodes: e.target.checked ? [...p.roleCodes, role.roleCode] : p.roleCodes.filter((c) => c !== role.roleCode),
                      }))
                    }
                  />
                  {role.roleName}
                </label>
              ))}
            </div>
          </Field>
        </div>
        <div className="mt-4 flex gap-3">
          <Button icon={<Save size={16} />} onClick={() => void submit()}>{editingId ? '保存用户' : '创建用户'}</Button>
          <Button tone="secondary" onClick={reset}>重置</Button>
        </div>
      </Panel>
      <Panel className="p-5">
        <DataTable
          columns={['用户名', '显示名', '手机', '邮箱', '角色', '状态', '操作']}
          rows={users.map((user) => [
            user.username, user.displayName, user.phone ?? '-', user.email ?? '-', user.roleCodes.join(', ') || '-',
            <Tag tone={statusTone(user.status)}>{statusName(user.status)}</Tag>,
            <div className="flex gap-2">
              <Button tone="ghost" onClick={() => { setEditingId(user.id); setForm({ username: user.username, password: '', displayName: user.displayName, phone: user.phone ?? '', email: user.email ?? '', userType: user.userType, status: user.status, roleCodes: user.roleCodes }); }}>编辑</Button>
              <Button tone="ghost" onClick={() => void systemApi.patchUserStatus(user.id, user.status === 'ACTIVE' ? 'INACTIVE' : 'ACTIVE').then(onReload)}>{user.status === 'ACTIVE' ? '停用' : '启用'}</Button>
            </div>,
          ])}
        />
      </Panel>
    </>
  );
}
