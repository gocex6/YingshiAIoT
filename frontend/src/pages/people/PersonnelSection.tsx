import { useState } from 'react';
import { Save } from 'lucide-react';
import { organizationApi } from '../../lib/api';
import { statusName, statusTone } from '../../lib/runtime';
import type { Personnel, TeamApi } from '../../types';
import { Button, DataTable, Field, Input, Panel, SectionTitle, Select, Tag } from '../../components/ui';

interface Props {
  personnel: Personnel[];
  teams: TeamApi[];
  onReload: () => void;
}

export default function PersonnelSection({ personnel, teams, onReload }: Props) {
  const [editingId, setEditingId] = useState<number | null>(null);
  const [form, setForm] = useState({ projectId: 1, teamId: '', userId: '', personnelNo: '', name: '', phone: '', roleType: 'SAFETY_OFFICER', certificateNo: '', status: 'ACTIVE' });

  const reset = () => {
    setEditingId(null);
    setForm({ projectId: 1, teamId: '', userId: '', personnelNo: '', name: '', phone: '', roleType: 'SAFETY_OFFICER', certificateNo: '', status: 'ACTIVE' });
  };

  const submit = async () => {
    const payload = { ...form, teamId: form.teamId ? Number(form.teamId) : undefined, userId: form.userId ? Number(form.userId) : undefined };
    if (editingId) {
      await organizationApi.updatePersonnel(editingId, payload);
    } else {
      await organizationApi.createPersonnel(payload);
    }
    reset();
    onReload();
  };

  return (
    <>
      <Panel className="p-5">
        <SectionTitle title={editingId ? '编辑人员' : '新增人员'} />
        <div className="mt-4 grid grid-cols-4 gap-4">
          <Field label="人员编号"><Input value={form.personnelNo} onChange={(e) => setForm((p) => ({ ...p, personnelNo: e.target.value }))} /></Field>
          <Field label="姓名"><Input value={form.name} onChange={(e) => setForm((p) => ({ ...p, name: e.target.value }))} /></Field>
          <Field label="手机号"><Input value={form.phone} onChange={(e) => setForm((p) => ({ ...p, phone: e.target.value }))} /></Field>
          <Field label="角色类型"><Input value={form.roleType} onChange={(e) => setForm((p) => ({ ...p, roleType: e.target.value }))} /></Field>
          <Field label="班组">
            <Select value={form.teamId} onChange={(e) => setForm((p) => ({ ...p, teamId: e.target.value }))}>
              <option value="">请选择</option>
              {teams.map((t) => (<option key={t.id} value={t.id}>{t.teamName}</option>))}
            </Select>
          </Field>
          <Field label="系统用户 ID"><Input value={form.userId} onChange={(e) => setForm((p) => ({ ...p, userId: e.target.value }))} /></Field>
          <Field label="证书编号"><Input value={form.certificateNo} onChange={(e) => setForm((p) => ({ ...p, certificateNo: e.target.value }))} /></Field>
          <Field label="状态">
            <Select value={form.status} onChange={(e) => setForm((p) => ({ ...p, status: e.target.value }))}>
              <option value="ACTIVE">启用</option>
              <option value="INACTIVE">停用</option>
            </Select>
          </Field>
        </div>
        <div className="mt-4 flex gap-3">
          <Button icon={<Save size={16} />} onClick={() => void submit()}>{editingId ? '保存人员' : '创建人员'}</Button>
          <Button tone="secondary" onClick={reset}>重置</Button>
        </div>
      </Panel>
      <Panel className="p-5">
        <DataTable
          columns={['ID', '编号', '姓名', '班组', '手机号', '角色类型', '状态', '操作']}
          rows={personnel.map((item) => [
            item.id, item.personnelNo, item.name, item.teamName ?? '-', item.phone ?? '-', item.roleType,
            <Tag tone={statusTone(item.status)}>{statusName(item.status)}</Tag>,
            <div className="flex gap-2">
              <Button tone="ghost" onClick={() => { setEditingId(item.id); setForm({ projectId: item.projectId, teamId: item.teamId ? String(item.teamId) : '', userId: item.userId ? String(item.userId) : '', personnelNo: item.personnelNo, name: item.name, phone: item.phone ?? '', roleType: item.roleType, certificateNo: item.certificateNo ?? '', status: item.status }); }}>编辑</Button>
              <Button tone="ghost" onClick={() => void organizationApi.patchPersonnelStatus(item.id, item.status === 'ACTIVE' ? 'INACTIVE' : 'ACTIVE').then(onReload)}>{item.status === 'ACTIVE' ? '停用' : '启用'}</Button>
              <Button tone="ghost" onClick={() => void organizationApi.deletePersonnel(item.id).then(onReload)}>删除</Button>
            </div>,
          ])}
        />
      </Panel>
    </>
  );
}
