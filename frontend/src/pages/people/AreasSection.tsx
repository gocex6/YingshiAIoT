import { useState } from 'react';
import { Save } from 'lucide-react';
import { organizationApi } from '../../lib/api';
import { levelName, statusName, statusTone } from '../../lib/runtime';
import type { AreaApi } from '../../types';
import { Button, DataTable, Field, Input, Panel, SectionTitle, Select, Tag } from '../../components/ui';

interface Props {
  areas: AreaApi[];
  onReload: () => void;
}

export default function AreasSection({ areas, onReload }: Props) {
  const [editingId, setEditingId] = useState<number | null>(null);
  const [form, setForm] = useState({ projectId: 1, parentId: '', areaCode: '', areaName: '', riskLevel: 'IMPORTANT', description: '', status: 'ENABLED' });

  const reset = () => {
    setEditingId(null);
    setForm({ projectId: 1, parentId: '', areaCode: '', areaName: '', riskLevel: 'IMPORTANT', description: '', status: 'ENABLED' });
  };

  const submit = async () => {
    const payload = { ...form, parentId: form.parentId ? Number(form.parentId) : undefined };
    if (editingId) {
      await organizationApi.updateArea(editingId, payload);
    } else {
      await organizationApi.createArea(payload);
    }
    reset();
    onReload();
  };

  return (
    <>
      <Panel className="p-5">
        <SectionTitle title={editingId ? '编辑区域' : '新增区域'} />
        <div className="mt-4 grid grid-cols-4 gap-4">
          <Field label="区域编码"><Input value={form.areaCode} onChange={(e) => setForm((p) => ({ ...p, areaCode: e.target.value }))} /></Field>
          <Field label="区域名称"><Input value={form.areaName} onChange={(e) => setForm((p) => ({ ...p, areaName: e.target.value }))} /></Field>
          <Field label="父级区域">
            <Select value={form.parentId} onChange={(e) => setForm((p) => ({ ...p, parentId: e.target.value }))}>
              <option value="">无</option>
              {areas.map((a) => (<option key={a.id} value={a.id}>{a.areaName}</option>))}
            </Select>
          </Field>
          <Field label="风险等级">
            <Select value={form.riskLevel} onChange={(e) => setForm((p) => ({ ...p, riskLevel: e.target.value }))}>
              <option value="CRITICAL">严重</option>
              <option value="IMPORTANT">重要</option>
              <option value="NORMAL">普通</option>
            </Select>
          </Field>
          <Field label="描述"><Input value={form.description} onChange={(e) => setForm((p) => ({ ...p, description: e.target.value }))} className="col-span-2" /></Field>
          <Field label="状态">
            <Select value={form.status} onChange={(e) => setForm((p) => ({ ...p, status: e.target.value }))}>
              <option value="ENABLED">启用</option>
              <option value="DISABLED">停用</option>
            </Select>
          </Field>
        </div>
        <div className="mt-4 flex gap-3">
          <Button icon={<Save size={16} />} onClick={() => void submit()}>{editingId ? '保存区域' : '创建区域'}</Button>
          <Button tone="secondary" onClick={reset}>重置</Button>
        </div>
      </Panel>
      <Panel className="p-5">
        <DataTable
          columns={['编码', '名称', '风险等级', '状态', '描述', '操作']}
          rows={areas.map((item) => [
            item.areaCode, item.areaName,
            <Tag tone={statusTone(item.riskLevel)}>{levelName(item.riskLevel)}</Tag>,
            <Tag tone={statusTone(item.status)}>{statusName(item.status)}</Tag>,
            item.description ?? '-',
            <div className="flex gap-2">
              <Button tone="ghost" onClick={() => { setEditingId(item.id); setForm({ projectId: item.projectId, parentId: item.parentId ? String(item.parentId) : '', areaCode: item.areaCode, areaName: item.areaName, riskLevel: item.riskLevel, description: item.description ?? '', status: item.status }); }}>编辑</Button>
              <Button tone="ghost" onClick={() => void organizationApi.patchAreaStatus(item.id, item.status === 'ENABLED' ? 'DISABLED' : 'ENABLED').then(onReload)}>{item.status === 'ENABLED' ? '停用' : '启用'}</Button>
              <Button tone="ghost" onClick={() => void organizationApi.deleteArea(item.id).then(onReload)}>删除</Button>
            </div>,
          ])}
        />
      </Panel>
    </>
  );
}
