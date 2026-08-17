import { useEffect, useMemo, useState } from 'react';
import { Save } from 'lucide-react';
import { aiRuleApi, deviceApi, organizationApi } from '../../lib/api';
import { eventTypeName, levelName, statusName, statusTone } from '../../lib/runtime';
import type { AiRule, AreaApi, DeviceApi } from '../../types';
import { Button, DataTable, ErrorBanner, Field, Input, Panel, SectionTitle, Select, Tag } from '../../components/ui';

export default function AiRulesSection() {
  const [rules, setRules] = useState<AiRule[]>([]);
  const [devices, setDevices] = useState<DeviceApi[]>([]);
  const [areas, setAreas] = useState<AreaApi[]>([]);
  const [error, setError] = useState('');
  const [editingRule, setEditingRule] = useState<AiRule | null>(null);
  const [ruleForm, setRuleForm] = useState({
    policyName: '',
    detectType: 'HELMET',
    threshold: '0.85',
    alarmLevel: 'IMPORTANT',
    cooldownSeconds: '300',
    targetType: 'DEVICE',
    targetId: '',
    status: 'ENABLED',
  });

  const loadRules = async () => {
    setError('');
    try {
      setRules(await aiRuleApi.list());
    } catch (e) {
      setError((e as Error).message);
    }
  };

  useEffect(() => {
    void loadRules();
    void deviceApi.list().then(setDevices).catch(() => {});
    void organizationApi.areas().then(setAreas).catch(() => {});
  }, []);

  const areaNameById = useMemo(() => new Map(areas.map((item) => [item.id, item.areaName])), [areas]);

  const resetRuleForm = () => {
    setEditingRule(null);
    setRuleForm({
      policyName: '',
      detectType: 'HELMET',
      threshold: '0.85',
      alarmLevel: 'IMPORTANT',
      cooldownSeconds: '300',
      targetType: 'DEVICE',
      targetId: '',
      status: 'ENABLED',
    });
  };

  const submitRule = async () => {
    const payload = {
      policyName: ruleForm.policyName,
      detectType: ruleForm.detectType,
      threshold: Number(ruleForm.threshold),
      alarmLevel: ruleForm.alarmLevel,
      cooldownSeconds: Number(ruleForm.cooldownSeconds),
      targetType: ruleForm.targetType as 'DEVICE' | 'AREA',
      targetId: Number(ruleForm.targetId),
      status: ruleForm.status as 'ENABLED' | 'DISABLED',
    };
    if (editingRule) {
      await aiRuleApi.update(editingRule.id, payload);
    } else {
      await aiRuleApi.create(payload);
    }
    resetRuleForm();
    await loadRules();
  };

  const startEditRule = (rule: AiRule) => {
    setEditingRule(rule);
    setRuleForm({
      policyName: rule.policyName,
      detectType: rule.detectType,
      threshold: String(rule.threshold),
      alarmLevel: rule.alarmLevel,
      cooldownSeconds: String(rule.cooldownSeconds),
      targetType: rule.targetType,
      targetId: String(rule.targetId),
      status: rule.status,
    });
  };

  const toggleRuleStatus = async (rule: AiRule) => {
    await aiRuleApi.patchStatus(rule.id, rule.status === 'ENABLED' ? 'DISABLED' : 'ENABLED');
    await loadRules();
  };

  return (
    <>
      <ErrorBanner message={error} />
      <Panel className="p-5">
        <SectionTitle title={editingRule ? '编辑 AI 规则' : '新增 AI 规则'} />
        <div className="mt-4 grid grid-cols-4 gap-4">
          <Field label="规则名称"><Input value={ruleForm.policyName} onChange={(e) => setRuleForm((prev) => ({ ...prev, policyName: e.target.value }))} /></Field>
          <Field label="检测类型">
            <Select value={ruleForm.detectType} onChange={(e) => setRuleForm((prev) => ({ ...prev, detectType: e.target.value }))}>
              <option value="HELMET">安全帽</option>
              <option value="REFLECTIVE_VEST">反光衣</option>
              <option value="SMOKE_FIRE">烟火</option>
              <option value="AREA_INTRUSION">区域入侵</option>
              <option value="PERSON">人员检测</option>
            </Select>
          </Field>
          <Field label="阈值"><Input value={ruleForm.threshold} onChange={(e) => setRuleForm((prev) => ({ ...prev, threshold: e.target.value }))} /></Field>
          <Field label="告警等级">
            <Select value={ruleForm.alarmLevel} onChange={(e) => setRuleForm((prev) => ({ ...prev, alarmLevel: e.target.value }))}>
              <option value="CRITICAL">严重</option>
              <option value="IMPORTANT">重要</option>
              <option value="NORMAL">普通</option>
            </Select>
          </Field>
          <Field label="冷却时间（秒）"><Input value={ruleForm.cooldownSeconds} onChange={(e) => setRuleForm((prev) => ({ ...prev, cooldownSeconds: e.target.value }))} /></Field>
          <Field label="绑定类型">
            <Select value={ruleForm.targetType} onChange={(e) => setRuleForm((prev) => ({ ...prev, targetType: e.target.value, targetId: '' }))}>
              <option value="DEVICE">设备</option>
              <option value="AREA">区域</option>
            </Select>
          </Field>
          <Field label="绑定对象">
            <Select value={ruleForm.targetId} onChange={(e) => setRuleForm((prev) => ({ ...prev, targetId: e.target.value }))}>
              <option value="">请选择</option>
              {(ruleForm.targetType === 'DEVICE' ? devices : areas).map((item) => (
                <option key={item.id} value={item.id}>{'deviceName' in item ? item.deviceName : item.areaName}</option>
              ))}
            </Select>
          </Field>
          <Field label="状态">
            <Select value={ruleForm.status} onChange={(e) => setRuleForm((prev) => ({ ...prev, status: e.target.value }))}>
              <option value="ENABLED">启用</option>
              <option value="DISABLED">停用</option>
            </Select>
          </Field>
        </div>
        <div className="mt-4 flex gap-3">
          <Button icon={<Save size={16} />} onClick={() => void submitRule()}>{editingRule ? '保存规则' : '创建规则'}</Button>
          <Button tone="secondary" onClick={resetRuleForm}>重置</Button>
        </div>
      </Panel>
      <Panel className="p-5">
        <DataTable
          columns={['规则名称', '类型', '阈值', '等级', '绑定对象', '状态', '操作']}
          rows={rules.map((rule) => [
            rule.policyName,
            eventTypeName(rule.detectType),
            rule.threshold,
            <Tag tone={statusTone(rule.alarmLevel)}>{levelName(rule.alarmLevel)}</Tag>,
            `${rule.targetType === 'DEVICE' ? '设备' : '区域'} / ${rule.targetName ?? areaNameById.get(rule.targetId) ?? rule.targetId}`,
            <Tag tone={statusTone(rule.status)}>{statusName(rule.status)}</Tag>,
            <div className="flex gap-2">
              <Button tone="ghost" onClick={() => startEditRule(rule)}>编辑</Button>
              <Button tone="ghost" onClick={() => void toggleRuleStatus(rule)}>{rule.status === 'ENABLED' ? '停用' : '启用'}</Button>
            </div>,
          ])}
        />
      </Panel>
    </>
  );
}
