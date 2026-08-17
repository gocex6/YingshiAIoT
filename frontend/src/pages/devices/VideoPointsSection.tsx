import { useEffect, useState } from 'react';
import { videoApi } from '../../lib/api';
import { eventTypeName, statusName, statusTone } from '../../lib/runtime';
import type { VideoPoint } from '../../types';
import { DataTable, ErrorBanner, Panel, SectionTitle, Tag } from '../../components/ui';

export default function VideoPointsSection() {
  const [points, setPoints] = useState<VideoPoint[]>([]);
  const [error, setError] = useState('');

  useEffect(() => {
    void videoApi.points().then(setPoints).catch((e) => setError((e as Error).message));
  }, []);

  return (
    <>
      <ErrorBanner message={error} />
      <Panel className="p-5">
        <SectionTitle title="点位配置" desc="展示来自视频点位接口的点位、通道和风险类型信息。" />
        <div className="mt-4">
          <DataTable
            columns={['点位名称', '设备', '通道号', '区域', '风险类型', '设备状态']}
            rows={points.map((point) => [
              point.pointName,
              point.deviceName,
              point.channelNo,
              point.areaName ?? '-',
              point.riskType ? eventTypeName(point.riskType) : '-',
              <Tag tone={statusTone(point.onlineStatus)}>{statusName(point.onlineStatus)}</Tag>,
            ])}
          />
        </div>
      </Panel>
    </>
  );
}
