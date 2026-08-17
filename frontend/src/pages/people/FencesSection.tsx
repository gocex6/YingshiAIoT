import { useState } from 'react';
import { Save } from 'lucide-react';
import { organizationApi } from '../../lib/api';
import { eventTypeName, statusName, statusTone } from '../../lib/runtime';
import type { AreaApi, FenceApi } from '../../types';
import { Button, DataTable, Field, Input, Panel, SectionTitle, Select, Tag, Textarea } from '../../components/ui';

interface Props {
  fences: FenceApi[];
  areas: AreaApi[];
  onReload: () => void;
}

export default function FencesSection({ fences, areas, onReload }: Props) {
  const [editingId, setEditingId] = useState<number | null>(null);
  const [form, setForm] = useState({ projectId: 1, areaId: '', fenceCode: '', fenceName: '', riskType: 'AREA_INTRUSION', geometryJson: '{"type":"Polygon","coordinates":[]}', status: 'ENABLED' });

  const reset = () => {
    setEditingId(null);
    setForm({ projectId: 1, areaId: '', fenceCode: '', fenceName: '', riskType: 'AREA_INTRUSION', geometryJson: '{"type":"Polygon","coordinates":[]}', status: 'ENABLED' });
  };

  const submit = async () => {
    const payload = { ...form, areaId: Number(form.areaId) };
    if (editingId) {
      await organizationApi.updateFence(editingId, payload);
    } else {
      await organizationApi.createFence(payload);
    }
    reset();
    onReload();
  };

  return (
    <>
      <Panel className="p-5">
        <SectionTitle title={editingId ? '编辑电子围栏' : '新增电子围栏'} />
        <div className="mt-4 grid grid-cols-4 gap-4">
          <Field label="围栏编码"><Input value={form.fenceCode} onChange={(e) => setForm((p) => ({ ...p, fenceCode: e.target.value }))} /></Field>
          <Field label="围栏名称"><Input value={form.fenceName} onChange={(e) => setForm((p) => ({ ...p, fenceName: e.target.value }))} /></Field>
          <Field label="所属区域">
            <Select value={form.areaId} onChange={(e) => setForm((p) => ({ ...p, areaId: e.target.value }))}>
              <option value="">请选择</option>
              {areas.map((a) => (<option key={a.id} value={a.id}>{a.areaName}</option>))}
            </Select>
          </Field>
          <Field label="风险类型">
            <Select value={form.riskType} onChange={(e) => setForm((p) => ({ ...p, riskType: e.target.value }))}>
              <option value="AREA_INTRUSION">区域入侵</option>
              <option value="SMOKE_FIRE">烟火</option>
              <option value="PERSON">人员检测</option>
            </Select>
          </Field>
          <Field label="几何 JSON">
            <Textarea rows={4} value={form.geometryJson} onChange={(e) => setForm((p) => ({ ...p, geometryJson: e.target.value }))} className="col-span-3" />
          </Field>
          <Field label="状态">
            <Select value={form.status} onChange={(e) => setForm((p) => ({ ...p, status: e.target.value }))}>
              <option value="ENABLED">启用</option>
              <option value="DISABLED">停用</option>
            </Select>
          </Field>
        </div>
        <div className="mt-4 flex gap-3">
          <Button icon={<Save size={16} />} onClick={() => void submit()}>{editingId ? '保存围栏' : '创建围栏'}</Button>
          <Button tone="secondary" onClick={reset}>重置</Button>
        </div>
      </Panel>
      <Panel className="p-5">
        <DataTable
          columns={['编码', '名称', '区域', '风险类型', '状态', '操作']}
          rows={fences.map((item) => [
            item.fenceCode, item.fenceName, item.areaName ?? String(item.areaId), eventTypeName(item.riskType),
            <Tag tone={statusTone(item.status)}>{statusName(item.status)}</Tag>,
            <div className="flex gap-2">
              <Button tone="ghost" onClick={() => { setEditingId(item.id); setForm({ projectId: item.projectId, areaId: String(item.areaId), fenceCode: item.fenceCode, fenceName: item.fenceName, riskType: item.riskType, geometryJson: item.geometryJson, status: item.status }); }}>编辑</Button>
              <Button tone="ghost" onClick={() => void organizationApi.patchFenceStatus(item.id, item.status === 'ENABLED' ? 'DISABLED' : 'ENABLED').then(onReload)}>{item.status === 'ENABLED' ? '停用' : '启用'}</Button>
              <Button tone="ghost" onClick={() => void organizationApi.deleteFence(item.id).then(onReload)}>删除</Button>
            </div>,
          ])}
        />
      </Panel>
    </>
  );
}
