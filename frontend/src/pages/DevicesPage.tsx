import { useNavigate, useParams } from 'react-router-dom';
import { SectionTitle, Tabs, Toolbar } from '../components/ui';
import DeviceListSection from './devices/DeviceListSection';
import VideoPointsSection from './devices/VideoPointsSection';
import AiRulesSection from './devices/AiRulesSection';

type DeviceSection = 'list' | 'points' | 'rules';

const sectionItems = [
  { key: 'list', label: '设备列表' },
  { key: 'points', label: '点位配置' },
  { key: 'rules', label: 'AI 规则配置' },
] satisfies { key: DeviceSection; label: string }[];

export default function DevicesPage() {
  const navigate = useNavigate();
  const params = useParams();
  const section = (params.section as DeviceSection) || 'list';

  return (
    <div className="space-y-5">
      <Toolbar>
        <SectionTitle title="设备中心" desc="统一管理设备接入、点位配置和 AI 规则绑定。" />
        <div className="ml-auto">
          <Tabs value={section} onChange={(value) => navigate(`/devices/${value}`)} items={sectionItems} />
        </div>
      </Toolbar>

      {section === 'list' && <DeviceListSection />}
      {section === 'points' && <VideoPointsSection />}
      {section === 'rules' && <AiRulesSection />}
    </div>
  );
}
