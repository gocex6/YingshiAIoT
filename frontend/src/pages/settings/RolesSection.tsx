import { useState } from 'react';
import clsx from 'clsx';
import { Save } from 'lucide-react';
import { systemApi } from '../../lib/api';
import type { PermissionApi, RoleApi } from '../../types';
import { Button, Panel, SectionTitle } from '../../components/ui';

interface Props {
  roles: RoleApi[];
  permissions: PermissionApi[];
  onReload: () => void;
}

export default function RolesSection({ roles, permissions, onReload }: Props) {
  const [editingRoleId, setEditingRoleId] = useState<number | null>(null);
  const [rolePermissionCodes, setRolePermissionCodes] = useState<string[]>([]);

  return (
    <div className="grid grid-cols-[0.9fr_1.1fr] gap-4">
      <Panel className="p-5">
        <SectionTitle title="角色列表" />
        <div className="mt-4 space-y-3">
          {roles.map((role) => (
            <button
              key={role.id}
              onClick={() => { setEditingRoleId(role.id); setRolePermissionCodes(role.permissionCodes); }}
              className={clsx('w-full rounded-md border px-4 py-3 text-left transition', editingRoleId === role.id ? 'border-[#2F80ED] bg-blue-50' : 'border-slate-200 hover:bg-slate-50')}
            >
              <div className="font-semibold text-slate-900">{role.roleName}</div>
              <div className="mt-1 text-xs text-slate-500">{role.roleCode}</div>
            </button>
          ))}
        </div>
      </Panel>
      <Panel className="p-5">
        <SectionTitle title="角色权限分配" desc="保存时覆盖该角色全部权限编码。" />
        {editingRoleId ? (
          <>
            <div className="mt-4 grid max-h-[460px] grid-cols-2 gap-2 overflow-auto rounded-lg border border-slate-200 p-4">
              {permissions.map((perm) => (
                <label key={perm.id} className="flex items-center gap-2 text-sm text-slate-600">
                  <input
                    type="checkbox"
                    checked={rolePermissionCodes.includes(perm.permissionCode)}
                    onChange={(e) =>
                      setRolePermissionCodes((cur) =>
                        e.target.checked ? [...cur, perm.permissionCode] : cur.filter((c) => c !== perm.permissionCode),
                      )
                    }
                  />
                  <span>{perm.permissionName}</span>
                  <span className="text-xs text-slate-400">{perm.permissionCode}</span>
                </label>
              ))}
            </div>
            <div className="mt-4 flex gap-3">
              <Button icon={<Save size={16} />} onClick={() => void systemApi.updateRolePermissions(editingRoleId, rolePermissionCodes).then(() => { setEditingRoleId(null); setRolePermissionCodes([]); onReload(); })}>保存权限</Button>
              <Button tone="secondary" onClick={() => setEditingRoleId(null)}>取消</Button>
            </div>
          </>
        ) : (
          <p className="mt-4 text-sm text-slate-500">请选择左侧角色。</p>
        )}
      </Panel>
    </div>
  );
}
