import { useState } from 'react';
import { Save } from 'lucide-react';
import { systemApi } from '../../lib/api';
import { statusName, statusTone } from '../../lib/runtime';
import type { MessageTemplateApi } from '../../types';
import { Button, DataTable, Field, Input, Panel, SectionTitle, Select, Tag, Textarea } from '../../components/ui';

interface Props {
  templates: MessageTemplateApi[];
  onReload: () => void;
}

export default function TemplatesSection({ templates, onReload }: Props) {
  const [editingId, setEditingId] = useState<number | null>(null);
  const [form, setForm] = useState({ templateCode: '', templateName: '', channel: 'WEB', titleTemplate: '', contentTemplate: '', status: 'ENABLED' });

  const reset = () => {
    setEditingId(null);
    setForm({ templateCode: '', templateName: '', channel: 'WEB', titleTemplate: '', contentTemplate: '', status: 'ENABLED' });
  };

  const submit = async () => {
    if (editingId) {
      await systemApi.updateTemplate(editingId, form);
    } else {
      await systemApi.createTemplate(form);
    }
    reset();
    onReload();
  };

  return (
    <>
      <Panel className="p-5">
        <SectionTitle title={editingId ? '编辑消息模板' : '新增消息模板'} />
        <div className="mt-4 grid grid-cols-3 gap-4">
          <Field label="模板编码"><Input value={form.templateCode} onChange={(e) => setForm((p) => ({ ...p, templateCode: e.target.value }))} /></Field>
          <Field label="模板名称"><Input value={form.templateName} onChange={(e) => setForm((p) => ({ ...p, templateName: e.target.value }))} /></Field>
          <Field label="通道">
            <Select value={form.channel} onChange={(e) => setForm((p) => ({ ...p, channel: e.target.value }))}>
              <option value="WEB">站内消息</option>
              <option value="SMS">短信</option>
              <option value="IM">IM</option>
            </Select>
          </Field>
          <Field label="标题模板"><Input value={form.titleTemplate} onChange={(e) => setForm((p) => ({ ...p, titleTemplate: e.target.value }))} className="col-span-3" /></Field>
          <Field label="内容模板"><Textarea rows={4} value={form.contentTemplate} onChange={(e) => setForm((p) => ({ ...p, contentTemplate: e.target.value }))} className="col-span-3" /></Field>
          <Field label="状态">
            <Select value={form.status} onChange={(e) => setForm((p) => ({ ...p, status: e.target.value }))}>
              <option value="ENABLED">启用</option>
              <option value="DISABLED">停用</option>
            </Select>
          </Field>
        </div>
        <div className="mt-4 flex gap-3">
          <Button icon={<Save size={16} />} onClick={() => void submit()}>{editingId ? '保存模板' : '创建模板'}</Button>
          <Button tone="secondary" onClick={reset}>重置</Button>
        </div>
      </Panel>
      <Panel className="p-5">
        <DataTable
          columns={['编码', '名称', '通道', '状态', '标题模板', '操作']}
          rows={templates.map((t) => [
            t.templateCode, t.templateName, t.channel,
            <Tag tone={statusTone(t.status)}>{statusName(t.status)}</Tag>, t.titleTemplate,
            <div className="flex gap-2">
              <Button tone="ghost" onClick={() => { setEditingId(t.id); setForm({ templateCode: t.templateCode, templateName: t.templateName, channel: t.channel, titleTemplate: t.titleTemplate, contentTemplate: t.contentTemplate, status: t.status }); }}>编辑</Button>
              <Button tone="ghost" onClick={() => void systemApi.patchTemplateStatus(t.id, t.status === 'ENABLED' ? 'DISABLED' : 'ENABLED').then(onReload)}>{t.status === 'ENABLED' ? '停用' : '启用'}</Button>
            </div>,
          ])}
        />
      </Panel>
    </>
  );
}
