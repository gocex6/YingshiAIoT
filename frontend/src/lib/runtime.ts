import type { AuthUser } from '../types';

export const TOKEN_KEY = 'ezviz_aiot_token';
export const USER_KEY = 'ezviz_aiot_user';

const runtimeBase = import.meta.env.VITE_API_BASE_URL?.trim();
const isDev = import.meta.env.DEV;

export const API_BASE_URL = (() => {
  if (runtimeBase) {
    return runtimeBase.replace(/\/$/, '');
  }
  if (isDev) {
    return '/api';
  }
  console.warn('VITE_API_BASE_URL 未配置，生产环境请求可能失败。');
  return '/api';
})();

export const DASHBOARD_MOCK = import.meta.env.VITE_DASHBOARD_MOCK === 'true';

type ApiErrorBody = {
  message?: string;
};

export function clearAuthStorage() {
  localStorage.removeItem(TOKEN_KEY);
  localStorage.removeItem(USER_KEY);
}

export function readStoredUser() {
  try {
    const raw = localStorage.getItem(USER_KEY);
    return raw ? (JSON.parse(raw) as AuthUser) : null;
  } catch {
    clearAuthStorage();
    return null;
  }
}

export function projectParam(): string {
  const user = readStoredUser();
  return `projectId=${user?.projectId ?? 1}`;
}

export async function apiRequest<T>(path: string, options: RequestInit = {}): Promise<T> {
  const token = localStorage.getItem(TOKEN_KEY);
  const response = await fetch(`${API_BASE_URL}${path}`, {
    ...options,
    headers: {
      'Content-Type': 'application/json',
      ...(token ? { Authorization: `Bearer ${token}` } : {}),
      ...options.headers,
    },
  });

  if (!response.ok) {
    let message = response.status === 403 ? '当前账号没有权限执行该操作。' : '服务暂不可用。';
    let errorBody: ApiErrorBody | undefined;

    try {
      errorBody = (await response.json()) as ApiErrorBody;
      if (errorBody.message) {
        message = errorBody.message;
      }
    } catch {
      if (response.statusText) {
        message = response.statusText;
      }
    }

    if ((response.status === 401 || response.status === 403) && token && !path.startsWith('/auth/login')) {
      clearAuthStorage();
      window.dispatchEvent(new Event('ezviz-auth-expired'));
      message = errorBody?.message || (response.status === 403 ? '账号已被禁用或权限不足。' : '登录已失效，请重新登录。');
    }

    throw new Error(message);
  }

  if (response.status === 204) {
    return undefined as T;
  }

  return response.json() as Promise<T>;
}

export async function fetchCurrentUser() {
  return apiRequest<AuthUser>('/auth/me');
}

export function toApiDateTime(value: string) {
  if (!value) return '';
  // Already in yyyy-MM-dd HH:mm:ss format (e.g. from epochToLocal)
  if (/^\d{4}-\d{2}-\d{2} \d{2}:\d{2}:\d{2}$/.test(value)) return value;
  // Convert from datetime-local input: "2026-05-25T08:27" -> "2026-05-25 08:27:00"
  return `${value.replace('T', ' ')}:00`;
}

export function formatDateTime(value?: string) {
  return value ? value.replace('T', ' ').slice(0, 19) : '-';
}

export function formatPercent(value?: number) {
  return typeof value === 'number' ? `${value.toFixed(1)}%` : '-';
}

export function statusTone(value?: string): 'danger' | 'warning' | 'success' | 'info' | 'neutral' {
  switch (value) {
    case 'CRITICAL':
    case 'PENDING_CONFIRM':
    case 'FAILED':
    case 'OFFLINE':
    case 'DISABLED':
    case 'INACTIVE':
      return 'danger';
    case 'IMPORTANT':
    case 'PROCESSING':
    case 'PENDING_REVIEW':
    case 'UNREAD':
    case 'EXPIRED':
    case 'MISSING':
    case 'AUTHORIZING':
      return 'warning';
    case 'ONLINE':
    case 'ENABLED':
    case 'ACTIVE':
    case 'CLOSED':
    case 'SENT':
    case 'READ':
    case 'VALID':
    case 'NOT_REQUIRED':
    case 'ADDED':
      return 'success';
    case 'NORMAL':
    case 'INFO':
    case 'FALSE_POSITIVE':
    case 'UNMATCHED':
    case 'UNMAPPED':
    case 'ALREADY_ADDED':
      return 'info';
    default:
      return 'neutral';
  }
}

export function eventTypeName(type?: string) {
  const map: Record<string, string> = {
    HELMET: '安全帽识别',
    REFLECTIVE_VEST: '反光衣识别',
    SMOKE_FIRE: '烟火识别',
    AREA_INTRUSION: '区域入侵',
    PERSON: '人员检测',
  };
  return type ? map[type] ?? type : '-';
}

export function levelName(level?: string) {
  const map: Record<string, string> = {
    CRITICAL: '严重',
    IMPORTANT: '重要',
    NORMAL: '普通',
  };
  return level ? map[level] ?? level : '-';
}

export function statusName(status?: string) {
  const map: Record<string, string> = {
    PENDING_CONFIRM: '待确认',
    PROCESSING: '处理中',
    PENDING_REVIEW: '待复核',
    CLOSED: '已关闭',
    FALSE_POSITIVE: '误报关闭',
    ONLINE: '在线',
    OFFLINE: '离线',
    ENABLED: '启用',
    DISABLED: '停用',
    ACTIVE: '启用',
    INACTIVE: '停用',
    SENT: '已发送',
    FAILED: '发送失败',
    MISSING: '未提供',
    VALID: '有效',
    EXPIRED: '已过期',
    NOT_REQUIRED: '无需验证码',
    READ: '已读',
    UNREAD: '未读',
    UNMATCHED: '未匹配',
    UNMAPPED: '未映射',
    AUTHORIZING: '授权中',
    ADDED: '已接入',
    ALREADY_ADDED: '已存在',
  };
  return status ? map[status] ?? status : '-';
}
