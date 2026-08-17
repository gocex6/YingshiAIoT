import { useState } from 'react';
import { Save } from 'lucide-react';
import { organizationApi } from '../../lib/api';
import { statusName, statusTone } from '../../lib/runtime';
import type { TeamApi } from '../../types';
import { Button, DataTable, Field, Input, Panel, SectionTitle, Tag } from '../../components/ui';

interface Props {
  teams: TeamApi[];
  onReload: () => void;
}

export default function TeamsSection({ teams, onReload }: Props) {
  const [editingId, setEditingId] = useState<number | null>(null);
  const [form, setForm] = useState({ projectId: 1, teamCode: '', teamName: '', leaderName: '', leaderPhone: '', status: 'ACTIVE' });

  const reset = () => {
    setEditingId(null);
    setForm({ projectId: 1, teamCode: '', teamName: '', leaderName: '', leaderPhone: '', status: 'ACTIVE' });
  };

  const submit = async () => {
    if (editingId) {
      await organizationApi.updateTeam(editingId, form);
    } else {
      await organizationApi.createTeam(form);
    }
    reset();
    onReload();
  };

  return (
    <>
      <Panel className="p-5">
        <SectionTitle title={editingId ? '编辑班组' : '新增班组'} />
        <div className="mt-4 grid grid-cols-4 gap-4">
          <Field label="班组编码"><Input value={form.teamCode} onChange={(e) => setForm((p) => ({ ...p, teamCode: e.target.value }))} /></Field>
          <Field label="班组名称"><Input value={form.teamName} onChange={(e) => setForm((p) => ({ ...p, teamName: e.target.value }))} /></Field>
          <Field label="负责人"><Input value={form.leaderName} onChange={(e) => setForm((p) => ({ ...p, leaderName: e.target.value }))} /></Field>
          <Field label="负责人电话"><Input value={form.leaderPhone} onChange={(e) => setForm((p) => ({ ...p, leaderPhone: e.target.value }))} /></Field>
        </div>
        <div className="mt-4 flex gap-3">
          <Button icon={<Save size={16} />} onClick={() => void submit()}>{editingId ? '保存班组' : '创建班组'}</Button>
          <Button tone="secondary" onClick={reset}>重置</Button>
        </div>
      </Panel>
      <Panel className="p-5">
        <DataTable
          columns={['编码', '名称', '负责人', '联系电话', '状态', '操作']}
          rows={teams.map((item) => [
            item.teamCode, item.teamName, item.leaderName ?? '-', item.leaderPhone ?? '-',
            <Tag tone={statusTone(item.status)}>{statusName(item.status)}</Tag>,
            <div className="flex gap-2">
              <Button tone="ghost" onClick={() => { setEditingId(item.id); setForm({ projectId: item.projectId, teamCode: item.teamCode, teamName: item.teamName, leaderName: item.leaderName ?? '', leaderPhone: item.leaderPhone ?? '', status: item.status }); }}>编辑</Button>
              <Button tone="ghost" onClick={() => void organizationApi.patchTeamStatus(item.id, item.status === 'ACTIVE' ? 'INACTIVE' : 'ACTIVE').then(onReload)}>{item.status === 'ACTIVE' ? '停用' : '启用'}</Button>
              <Button tone="ghost" onClick={() => void organizationApi.deleteTeam(item.id).then(onReload)}>删除</Button>
            </div>,
          ])}
        />
      </Panel>
    </>
  );
}
