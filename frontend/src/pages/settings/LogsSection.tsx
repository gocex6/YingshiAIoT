import { formatDateTime, statusTone } from '../../lib/runtime';
import type { AuditLogApi } from '../../types';
import { DataTable, Panel, SectionTitle, Tag } from '../../components/ui';

interface Props {
  logs: AuditLogApi[];
}

export default function LogsSection({ logs }: Props) {
  return (
    <Panel className="p-5">
      <SectionTitle title="操作日志" desc="规则配置、同步动作、系统管理与处置操作审计。" />
      <div className="mt-4">
        <DataTable
          columns={['时间', '模块', '动作', '描述', '操作人', '结果']}
          rows={logs.map((log) => [
            formatDateTime(log.auditedAt), log.moduleName, log.operationType, log.operationDesc,
            log.operatorName ?? log.operatorUserId ?? '-',
            <Tag tone={statusTone(log.resultStatus)}>{log.resultStatus}</Tag>,
          ])}
        />
      </div>
    </Panel>
  );
}
