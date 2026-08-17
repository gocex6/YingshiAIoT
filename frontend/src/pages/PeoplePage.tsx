import { useEffect, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { organizationApi } from '../lib/api';
import type { AreaApi, FenceApi, Personnel, TeamApi } from '../types';
import { ErrorBanner, Panel, SectionTitle, Tabs, Toolbar } from '../components/ui';
import PersonnelSection from './people/PersonnelSection';
import TeamsSection from './people/TeamsSection';
import AreasSection from './people/AreasSection';
import FencesSection from './people/FencesSection';

type Section = 'personnel' | 'teams' | 'areas' | 'fences';

const sectionItems = [
  { key: 'personnel', label: '人员档案' },
  { key: 'teams', label: '班组管理' },
  { key: 'areas', label: '区域管理' },
  { key: 'fences', label: '电子围栏' },
] satisfies { key: Section; label: string }[];

export default function PeoplePage() {
  const navigate = useNavigate();
  const params = useParams();
  const section = (params.section as Section) || 'personnel';

  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [personnel, setPersonnel] = useState<Personnel[]>([]);
  const [teams, setTeams] = useState<TeamApi[]>([]);
  const [areas, setAreas] = useState<AreaApi[]>([]);
  const [fences, setFences] = useState<FenceApi[]>([]);

  const loadAll = async () => {
    setError('');
    try {
      const [p, t, a, f] = await Promise.all([
        organizationApi.personnel(), organizationApi.teams(),
        organizationApi.areas(), organizationApi.fences(),
      ]);
      setPersonnel(p); setTeams(t); setAreas(a); setFences(f);
    } catch (e) {
      setError((e as Error).message);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { void loadAll(); }, []);

  return (
    <div className="space-y-5">
      <Toolbar>
        <SectionTitle title="人员与区域" desc="覆盖人员档案、班组管理、区域层级和电子围栏。" />
        <div className="ml-auto">
          <Tabs value={section} onChange={(value) => navigate(`/people/${value}`)} items={sectionItems} />
        </div>
      </Toolbar>
      <ErrorBanner message={error} />
      {loading ? (
        <Panel className="p-12 text-center text-sm text-slate-400">正在加载人员与区域数据...</Panel>
      ) : (
        <>
          {section === 'personnel' && <PersonnelSection personnel={personnel} teams={teams} onReload={loadAll} />}
          {section === 'teams' && <TeamsSection teams={teams} onReload={loadAll} />}
          {section === 'areas' && <AreasSection areas={areas} onReload={loadAll} />}
          {section === 'fences' && <FencesSection fences={fences} areas={areas} onReload={loadAll} />}
        </>
      )}
    </div>
  );
}
