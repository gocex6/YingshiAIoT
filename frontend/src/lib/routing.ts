import {
  BarChart3,
  Camera,
  Cpu,
  Eye,
  LayoutDashboard,
  ListChecks,
  MonitorPlay,
  Radio,
  RadioTower,
  ScanFace,
  Settings,
  ShieldCheck,
  Siren,
  Users,
  Video,
} from 'lucide-react';
import type { LucideIcon } from 'lucide-react';

export type NavChild = {
  key: string;
  label: string;
  path: string;
  requiredPermission?: string;
};

export type NavSection = {
  key: string;
  label: string;
  path: string;
  icon: LucideIcon;
  requiredPermission?: string;
  children?: NavChild[];
};

export const navSections: NavSection[] = [
  { key: 'dashboard', label: '监控大屏', path: '/dashboard', icon: LayoutDashboard, requiredPermission: 'dashboard:view' },
  {
    key: 'devices',
    label: '设备中心',
    path: '/devices/list',
    icon: RadioTower,
    requiredPermission: 'device:manage',
    children: [
      { key: 'device-list', label: '设备列表', path: '/devices/list' },
      { key: 'device-onboarding', label: '设备接入', path: '/devices/onboarding' },
      { key: 'device-points', label: '点位配置', path: '/devices/points' },
      { key: 'device-rules', label: 'AI 规则配置', path: '/devices/rules' },
    ],
  },
  {
    key: 'video',
    label: '视频中心',
    path: '/video/preview',
    icon: MonitorPlay,
    requiredPermission: 'video:view',
    children: [
      { key: 'video-preview', label: '实时预览', path: '/video/preview' },
      { key: 'video-ai-detect', label: 'AI 实时检测', path: '/video/ai-detect' },
      { key: 'video-playback', label: '历史回放', path: '/video/playback' },
      { key: 'video-live-streams', label: '直播流管理', path: '/video/live-streams', requiredPermission: 'device:manage' },
      { key: 'video-traffic', label: '流量分析', path: '/video/traffic', requiredPermission: 'device:manage' },
    ],
  },
  { key: 'ai-events', label: 'AI 事件中心', path: '/ai-events', icon: Camera, requiredPermission: 'ai_event:view', children: [
    { key: 'ai-events-list', label: 'AI 事件列表', path: '/ai-events' },
    { key: 'cloud-ai', label: 'Cloud AI 分析', path: '/cloud-ai' },
    { key: 'face-recognition', label: '人脸识别', path: '/face-recognition' },
    { key: 'face-logs', label: '人脸识别日志', path: '/face-logs' },
  ]},
  { key: 'alarms', label: '告警中心', path: '/alarms', icon: Siren, requiredPermission: 'alarm:manage', children: [
    { key: 'alarms-list', label: '告警列表', path: '/alarms' },
    { key: 'alarms-consumers', label: '消费者管理', path: '/alarms/consumers', requiredPermission: 'system:manage' },
  ]},
  { key: 'workflow', label: '处置闭环', path: '/workflow', icon: ListChecks, requiredPermission: 'workflow:manage' },
  {
    key: 'people',
    label: '人员与区域',
    path: '/people/personnel',
    icon: Users,
    requiredPermission: 'people:manage',
    children: [
      { key: 'people-personnel', label: '人员档案', path: '/people/personnel' },
      { key: 'people-teams', label: '班组管理', path: '/people/teams' },
      { key: 'people-areas', label: '区域管理', path: '/people/areas' },
      { key: 'people-fences', label: '电子围栏', path: '/people/fences' },
    ],
  },
  {
    key: 'settings',
    label: '系统设置',
    path: '/settings/users',
    icon: Settings,
    requiredPermission: 'system:manage',
    children: [
      { key: 'settings-users', label: '用户管理', path: '/settings/users' },
      { key: 'settings-roles', label: '角色权限', path: '/settings/roles' },
      { key: 'settings-templates', label: '消息模板', path: '/settings/templates' },
      { key: 'settings-logs', label: '操作日志', path: '/settings/logs' },
    ],
  },
];

export function hasPermission(permissions: string[] | undefined, required: string | undefined): boolean {
  if (!required) return true;
  if (!permissions || permissions.length === 0) return false;
  if (permissions.includes('*')) return true;
  return permissions.includes(required);
}

export function filterNavSections(sections: NavSection[], permissions: string[] | undefined): NavSection[] {
  return sections
    .filter((s) => hasPermission(permissions, s.requiredPermission))
    .map((s) => ({
      ...s,
      children: s.children?.filter((c) => hasPermission(permissions, c.requiredPermission)),
    }));
}

export function canAccessPath(pathname: string, permissions: string[] | undefined): boolean {
  const section = findSectionByPath(pathname);
  if (!hasPermission(permissions, section?.requiredPermission)) return false;
  const child = findChildByPath(pathname);
  if (child && !hasPermission(permissions, child.requiredPermission)) return false;
  return true;
}

export function findSectionByPath(pathname: string) {
  return navSections.find(
    (section) => pathname === section.path || section.children?.some((child) => pathname.startsWith(child.path)),
  );
}

export function findChildByPath(pathname: string) {
  return navSections
    .flatMap((section) => section.children ?? [])
    .find((child) => pathname.startsWith(child.path));
}

export function resolvePageTitle(pathname: string) {
  if (pathname.startsWith('/alarms/')) {
    return { section: '告警中心', page: pathname.includes('consumers') ? '消费者管理' : '告警详情' };
  }
  if (pathname.startsWith('/devices/detail/')) {
    return { section: '设备中心', page: '设备详情' };
  }
  if (pathname.startsWith('/cloud-ai')) {
    return { section: 'AI 事件中心', page: 'Cloud AI 分析' };
  }
  if (pathname.startsWith('/face-logs')) {
    return { section: 'AI 事件中心', page: '人脸识别日志' };
  }
  if (pathname.startsWith('/face-recognition')) {
    return { section: 'AI 事件中心', page: '人脸识别' };
  }
  if (pathname.startsWith('/video/ai-detect')) {
    return { section: '视频中心', page: 'AI 实时检测' };
  }
  if (pathname.startsWith('/video/traffic')) {
    return { section: '视频中心', page: '流量分析' };
  }
  if (pathname.startsWith('/video/live-streams/manage')) {
    return { section: '视频中心', page: '直播流管理' };
  }
  if (pathname.startsWith('/video/live-streams')) {
    return { section: '视频中心', page: '直播流 Dashboard' };
  }
  const section = findSectionByPath(pathname);
  const child = findChildByPath(pathname);
  return {
    section: section?.label ?? '智慧工地安全生产 AIoT 监管系统',
    page: child?.label ?? section?.label ?? '工作台',
  };
}

export function roleDisplayName(role?: string) {
  const roleNames: Record<string, string> = {
    ADMIN: '系统管理员',
    SAFETY_OFFICER: '安全员',
    TEAM_LEADER: '班组长',
    SUPERVISOR: '监管人员',
    CUSTOMER: '客户',
  };
  return role ? roleNames[role] ?? role : '-';
}

export const appBrand = {
  eyebrow: '智慧工地安全生产',
  title: 'AIoT 监管系统',
  fullTitle: '智慧工地安全生产 AIoT 监管系统',
};

export const brandIcon = ShieldCheck;
export const liveIcon = Radio;
export const playbackIcon = Video;
