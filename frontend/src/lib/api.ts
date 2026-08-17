import {
  apiRequest,
  fetchCurrentUser,
  projectParam,
  toApiDateTime,
} from './runtime';
import type {
  AiDetectionResponse,
  AiEventApi,
  AiModelDetectResponse,
  AiRule,
  AiRuleRequest,
  AlarmDetailData,
  AlarmPage,
  AlarmSyncResponse,
  AreaApi,
  AreaRequest,
  AuditLogApi,
  AuthUser,
  AuthorizationResponse,
  ChannelResponse,
  CloudAiEventResponse,
  ConcurrencyConfigResponse,
  ConsumerCreateResponse,
  ConsumerListResponse,
  CreateStreamRequest,
  DetectionRecordItem,
  DeviceApi,
  DeviceCapabilityResponse,
  DeviceStatusResponse,
  DeviceSupportResponse,
  DeviceSyncResult,
  DeviceVersionResponse,
  Distribution,
  EncodeFormatResponse,
  EventClipResponse,
  AccuracySummary,
  FaceCollectionResponse,
  FaceCompareResponse,
  FaceRecordResponse,
  FaceDetectResult,
  FaceRecognitionLogItem,
  FaceRegistrationResponse,
  FaceSearchResponse,
  FenceApi,
  FenceRequest,
  LiveRecordItem,
  IdentityCheckResponse,
  IdentityPictureCheckResponse,
  MessageTemplateApi,
  MessageTemplateRequest,
  NotificationApi,
  PermissionApi,
  Personnel,
  PersonnelRequest,
  PlaybackRecord,
  PointCapabilityResponse,
  PtzPresetCreateResponse,
  PtzPresetResponse,
  Ranking,
  RoleApi,
  Summary,
  SystemUser,
  SystemUserRequest,
  TeamApi,
  TeamRequest,
  TrafficDetailResponse,
  TrafficSummaryResponse,
  Trend,
  UnreadCountApi,
  VideoAddress,
  VideoPoint,
} from '../types';

export const authApi = {
  login: (username: string, password: string) =>
    apiRequest<{ token: string; user: AuthUser }>('/auth/login', {
      method: 'POST',
      body: JSON.stringify({ username, password }),
    }),
  me: fetchCurrentUser,
};

export const dashboardApi = {
  summary: (mock = false) => apiRequest<Summary>(`/dashboard/summary?${projectParam()}${mock ? '&mock=true' : ''}`),
  trend: (days = 7, mock = false) =>
    apiRequest<Trend[]>(`/dashboard/alarm-trend?days=${days}&${projectParam()}${mock ? '&mock=true' : ''}`),
  distribution: (mock = false) =>
    apiRequest<Distribution[]>(`/dashboard/alarm-type-distribution?${projectParam()}${mock ? '&mock=true' : ''}`),
  ranking: (limit = 10, mock = false) =>
    apiRequest<Ranking[]>(`/dashboard/device-risk-ranking?limit=${limit}&${projectParam()}${mock ? '&mock=true' : ''}`),
};

export const deviceApi = {
  list: (keyword = '') => {
    const query = new URLSearchParams({ projectId: '1' });
    if (keyword.trim()) query.set('keyword', keyword.trim());
    return apiRequest<DeviceApi[]>(`/devices?${query.toString()}`);
  },
  detail: (deviceId: number) => apiRequest<DeviceApi>(`/devices/${deviceId}`),
  update: (deviceId: number, payload: { deviceName: string; location?: string; remark?: string }) =>
    apiRequest<DeviceApi>(`/devices/${deviceId}`, { method: 'PUT', body: JSON.stringify(payload) }),
  remove: (deviceId: number) => apiRequest<void>(`/devices/${deviceId}?${projectParam()}`, { method: 'DELETE' }),
  sync: () => apiRequest<DeviceSyncResult>(`/devices/sync?${projectParam()}`, { method: 'POST' }),
  onboard: (payload: { deviceSerial: string; validateCode: string; areaId?: number; location?: string }) =>
    apiRequest<{ deviceSerial: string; deviceName?: string; status: string; authorizationRequired: boolean; message: string }>(
      '/devices/onboard',
      { method: 'POST', body: JSON.stringify(payload) },
    ),
  support: (id: number) => apiRequest<DeviceSupportResponse>(`/devices/${id}/support`),
  capabilities: (id: number) => apiRequest<DeviceCapabilityResponse>(`/devices/${id}/capabilities`),
  status: (id: number) => apiRequest<DeviceStatusResponse>(`/devices/${id}/status`),
  version: (id: number) => apiRequest<DeviceVersionResponse>(`/devices/${id}/version`),
  renameChannel: (id: number, channelNo: number, channelName: string) =>
    apiRequest<ChannelResponse>(`/devices/${id}/channels/${channelNo}`, {
      method: 'PUT',
      body: JSON.stringify({ channelName }),
    }),
  authorize: (id: number, mode: string) =>
    apiRequest<AuthorizationResponse>(`/devices/${id}/authorize/${mode}`, { method: 'POST' }),
};

export const aiRuleApi = {
  list: () => apiRequest<AiRule[]>(`/ai-rules?${projectParam()}`),
  create: (payload: AiRuleRequest) => apiRequest<AiRule>('/ai-rules', { method: 'POST', body: JSON.stringify(payload) }),
  update: (id: number, payload: AiRuleRequest) =>
    apiRequest<AiRule>(`/ai-rules/${id}`, { method: 'PUT', body: JSON.stringify(payload) }),
  patchStatus: (id: number, status: 'ENABLED' | 'DISABLED') =>
    apiRequest<void>(`/ai-rules/${id}/status`, { method: 'PATCH', body: JSON.stringify({ status }) }),
};

export const videoApi = {
  points: () => apiRequest<VideoPoint[]>(`/video/points?${projectParam()}`),
  capabilities: (pointId: number) => apiRequest<PointCapabilityResponse>(`/video/points/${pointId}/capabilities`),
  previewAddress: (pointId: number, quality = 1) =>
    apiRequest<VideoAddress>('/video/preview/address', { method: 'POST', body: JSON.stringify({ pointId, quality }) }),
  streamUrl: (pointId: number) => `/api/video/stream/${pointId}/live.m3u8`,
  streamPlaybackUrl: (pointId: number, startTime: string, endTime: string, quality = 1) =>
    `/api/video/stream/${pointId}/playback.m3u8?startTime=${encodeURIComponent(toApiDateTime(startTime))}&endTime=${encodeURIComponent(toApiDateTime(endTime))}&quality=${quality}`,
  playbackAddress: (pointId: number, startTime: string, endTime: string, quality = 1) =>
    apiRequest<VideoAddress>('/video/playback/address', {
      method: 'POST',
      body: JSON.stringify({ pointId, startTime: toApiDateTime(startTime), endTime: toApiDateTime(endTime), quality }),
    }),
  playbackRecords: (pointId?: string) =>
    apiRequest<PlaybackRecord[]>(`/video/playback/records?${projectParam()}${pointId ? `&pointId=${pointId}` : ''}`),
  ptzPresets: (pointId: number) => apiRequest<PtzPresetResponse[]>(`/video/ptz/presets?pointId=${pointId}`),
  ptzStart: (pointId: number, command: string, speed = 50) =>
    apiRequest<void>('/video/ptz/start', { method: 'POST', body: JSON.stringify({ pointId, command, speed }) }),
  ptzStop: (pointId: number) => apiRequest<void>('/video/ptz/stop', { method: 'POST', body: JSON.stringify({ pointId }) }),
  ptzGotoPreset: (pointId: number, presetId: number) =>
    apiRequest<void>(`/video/ptz/presets/${presetId}/goto?pointId=${pointId}`, { method: 'POST' }),
  submitAccessCode: (pointId: number, accessCode: string) =>
    apiRequest<void>('/video/access-codes', { method: 'POST', body: JSON.stringify({ pointId, accessCode }) }),
  clearAccessCode: (pointId: number) => apiRequest<void>(`/video/access-codes/${pointId}`, { method: 'DELETE' }),
  capture: (deviceSerial: string, channelNo: number, quality = 1) =>
    apiRequest<{ picUrl: string }>('/video/capture', { method: 'POST', body: JSON.stringify({ deviceSerial, channelNo, quality }) }),
  liveCloudRecords: (deviceSerial: string, channelNo: number, startTime: string, endTime: string) =>
    apiRequest<LiveRecordItem[]>(`/live/records/cloud?deviceSerial=${deviceSerial}&channelNo=${channelNo}&startTime=${toApiDateTime(startTime)}&endTime=${toApiDateTime(endTime)}`),
  liveLocalRecords: (deviceSerial: string, channelNo: number, startTime: string, endTime: string) =>
    apiRequest<LiveRecordItem[]>(`/live/records/local?deviceSerial=${deviceSerial}&channelNo=${channelNo}&startTime=${toApiDateTime(startTime)}&endTime=${toApiDateTime(endTime)}`),
  createPreset: (pointId: number, presetName: string) =>
    apiRequest<PtzPresetCreateResponse>('/video/ptz/presets', { method: 'POST', body: JSON.stringify({ pointId, presetName }) }),
  deletePreset: (presetId: number) => apiRequest<void>(`/video/ptz/presets/${presetId}`, { method: 'DELETE' }),
  enableEncryption: (deviceSerial: string) =>
    apiRequest<void>(`/video/encryption/enable?deviceSerial=${encodeURIComponent(deviceSerial)}`, { method: 'POST' }),
  disableEncryption: (deviceSerial: string) =>
    apiRequest<void>(`/video/encryption/disable?deviceSerial=${encodeURIComponent(deviceSerial)}`, { method: 'POST' }),
  setEncryptionPassword: (deviceSerial: string, password: string) =>
    apiRequest<void>(`/video/encryption/password?deviceSerial=${encodeURIComponent(deviceSerial)}&password=${encodeURIComponent(password)}`, { method: 'POST' }),
};

export const aiEventApi = {
  list: (eventType = '') => {
    const query = new URLSearchParams({ projectId: '1', size: '50' });
    if (eventType) query.set('eventType', eventType);
    return apiRequest<AiEventApi[]>(`/ai-events?${query.toString()}`);
  },
};

export const alarmApi = {
  list: (query: URLSearchParams) => apiRequest<AlarmPage>(`/alarms?${query.toString()}`),
  detail: (alarmId: number) => apiRequest<AlarmDetailData>(`/alarms/${alarmId}`),
  action: (alarmId: number, path: string, body: unknown) =>
    apiRequest<void>(`/alarms/${alarmId}/${path}`, { method: 'POST', body: JSON.stringify(body) }),
  eventPlayback: (alarmId: number) => apiRequest<EventClipResponse>(`/alarms/${alarmId}/event-playback`),
  createConsumer: (consumerName: string) =>
    apiRequest<ConsumerCreateResponse>('/alarms/consumers', { method: 'POST', body: JSON.stringify({ consumerName }) }),
  listConsumers: () => apiRequest<ConsumerListResponse>('/alarms/consumers'),
  deleteConsumer: (consumerName: string, consumerId: string) =>
    apiRequest<void>(`/alarms/consumers/${encodeURIComponent(consumerName)}?consumerId=${encodeURIComponent(consumerId)}`, { method: 'DELETE' }),
};

export const organizationApi = {
  personnel: () => apiRequest<Personnel[]>(`/personnel?${projectParam()}`),
  teams: () => apiRequest<TeamApi[]>(`/teams?${projectParam()}`),
  areas: () => apiRequest<AreaApi[]>(`/areas?${projectParam()}`),
  areaTree: () => apiRequest<AreaApi[]>(`/areas/tree?${projectParam()}`),
  fences: () => apiRequest<FenceApi[]>(`/electronic-fences?${projectParam()}`),
  createPersonnel: (payload: PersonnelRequest) =>
    apiRequest<Personnel>('/personnel', { method: 'POST', body: JSON.stringify(payload) }),
  updatePersonnel: (id: number, payload: Partial<PersonnelRequest>) =>
    apiRequest<Personnel>(`/personnel/${id}`, { method: 'PUT', body: JSON.stringify(payload) }),
  patchPersonnelStatus: (id: number, status: string) =>
    apiRequest<void>(`/personnel/${id}/status`, { method: 'PATCH', body: JSON.stringify({ status }) }),
  deletePersonnel: (id: number) => apiRequest<void>(`/personnel/${id}`, { method: 'DELETE' }),
  createTeam: (payload: TeamRequest) =>
    apiRequest<TeamApi>('/teams', { method: 'POST', body: JSON.stringify(payload) }),
  updateTeam: (id: number, payload: Partial<TeamRequest>) =>
    apiRequest<TeamApi>(`/teams/${id}`, { method: 'PUT', body: JSON.stringify(payload) }),
  patchTeamStatus: (id: number, status: string) =>
    apiRequest<void>(`/teams/${id}/status`, { method: 'PATCH', body: JSON.stringify({ status }) }),
  deleteTeam: (id: number) => apiRequest<void>(`/teams/${id}`, { method: 'DELETE' }),
  createArea: (payload: AreaRequest) =>
    apiRequest<AreaApi>('/areas', { method: 'POST', body: JSON.stringify(payload) }),
  updateArea: (id: number, payload: Partial<AreaRequest>) =>
    apiRequest<AreaApi>(`/areas/${id}`, { method: 'PUT', body: JSON.stringify(payload) }),
  patchAreaStatus: (id: number, status: string) =>
    apiRequest<void>(`/areas/${id}/status`, { method: 'PATCH', body: JSON.stringify({ status }) }),
  deleteArea: (id: number) => apiRequest<void>(`/areas/${id}`, { method: 'DELETE' }),
  createFence: (payload: FenceRequest) =>
    apiRequest<FenceApi>('/electronic-fences', { method: 'POST', body: JSON.stringify(payload) }),
  updateFence: (id: number, payload: Partial<FenceRequest>) =>
    apiRequest<FenceApi>(`/electronic-fences/${id}`, { method: 'PUT', body: JSON.stringify(payload) }),
  patchFenceStatus: (id: number, status: string) =>
    apiRequest<void>(`/electronic-fences/${id}/status`, { method: 'PATCH', body: JSON.stringify({ status }) }),
  deleteFence: (id: number) => apiRequest<void>(`/electronic-fences/${id}`, { method: 'DELETE' }),
};

export const systemApi = {
  users: () => apiRequest<SystemUser[]>('/system/users'),
  roles: () => apiRequest<RoleApi[]>('/system/roles'),
  permissions: () => apiRequest<PermissionApi[]>('/system/permissions'),
  templates: () => apiRequest<MessageTemplateApi[]>('/message-templates'),
  logs: () => apiRequest<AuditLogApi[]>(`/audit-logs?${projectParam()}&size=50`),
  createUser: (payload: SystemUserRequest) =>
    apiRequest<SystemUser>('/system/users', { method: 'POST', body: JSON.stringify(payload) }),
  updateUser: (id: number, payload: Partial<SystemUserRequest>) =>
    apiRequest<SystemUser>(`/system/users/${id}`, { method: 'PUT', body: JSON.stringify(payload) }),
  patchUserStatus: (id: number, status: string) =>
    apiRequest<void>(`/system/users/${id}/status`, { method: 'PATCH', body: JSON.stringify({ status }) }),
  updateRolePermissions: (id: number, permissionCodes: string[]) =>
    apiRequest<RoleApi>(`/system/roles/${id}/permissions`, {
      method: 'PUT',
      body: JSON.stringify({ permissionCodes }),
    }),
  createTemplate: (payload: MessageTemplateRequest) =>
    apiRequest<MessageTemplateApi>('/message-templates', { method: 'POST', body: JSON.stringify(payload) }),
  updateTemplate: (id: number, payload: Partial<MessageTemplateRequest>) =>
    apiRequest<MessageTemplateApi>(`/message-templates/${id}`, { method: 'PUT', body: JSON.stringify(payload) }),
  patchTemplateStatus: (id: number, status: string) =>
    apiRequest<void>(`/message-templates/${id}/status`, { method: 'PATCH', body: JSON.stringify({ status }) }),
};

export const notificationApi = {
  list: () => apiRequest<NotificationApi[]>(`/notifications?${projectParam()}`),
  unreadCount: () => apiRequest<UnreadCountApi>('/notifications/unread-count'),
  read: (id: number) => apiRequest<void>(`/notifications/${id}/read`, { method: 'POST' }),
};

export type LiveStreamApi = {
  streamId: string;
  accessType: number;
  status: number;
  clientNum: number;
  bitrate: number;
  bandwidth: number;
  latestPubTime: string;
};

export const liveApi = {
  streams: () => apiRequest<LiveStreamApi[]>('/live/streams?page=0&size=50'),
  createStream: (payload: CreateStreamRequest) =>
    apiRequest<string>('/live/streams', { method: 'POST', body: JSON.stringify(payload) }),
  patchStatus: (streamId: string, status: number) =>
    apiRequest<void>(`/live/streams/${streamId}/status?status=${status}`, { method: 'PUT' }),
  deleteStream: (streamId: string) => apiRequest<void>(`/live/streams/${streamId}`, { method: 'DELETE' }),
  address: (streamId: string, protocol: number) =>
    apiRequest<string>(`/live/streams/${streamId}/address?protocol=${protocol}&quality=1`),
  pushRecords: (streamId: string, startTime: string, endTime: string) =>
    apiRequest<{ recordList?: { client?: string; startTime: string; endTime: string }[] }>(
      `/live/streams/${streamId}/records?startTime=${encodeURIComponent(startTime)}&endTime=${encodeURIComponent(endTime)}`,
    ),
  trafficSummary: () => apiRequest<TrafficSummaryResponse>('/live/traffic/total'),
  trafficDaily: (startTime: string, endTime: string) =>
    apiRequest<TrafficDetailResponse>(`/live/traffic/daily?startTime=${encodeURIComponent(startTime)}&endTime=${encodeURIComponent(endTime)}`),
  trafficDay: (flowTime: string) =>
    apiRequest<TrafficDetailResponse>(`/live/traffic/day?flowTime=${encodeURIComponent(flowTime)}`),
  trafficDevice: (deviceSerial: string, startTime: string, endTime: string) =>
    apiRequest<TrafficDetailResponse>(`/live/traffic/device/${encodeURIComponent(deviceSerial)}?startTime=${encodeURIComponent(startTime)}&endTime=${encodeURIComponent(endTime)}`),
  getConcurrency: () => apiRequest<ConcurrencyConfigResponse>('/live/limit'),
  updateConcurrency: (payload: { maxLiveCount?: number }) => apiRequest<void>('/live/limit', { method: 'PUT', body: JSON.stringify(payload) }),
  invalidateAddress: (deviceSerial: string, urlId: string) =>
    apiRequest<void>(`/live/address/disable?deviceSerial=${encodeURIComponent(deviceSerial)}&urlId=${encodeURIComponent(urlId)}`, { method: 'POST' }),
  getEncodeFormat: (deviceSerial: string, channelNo = 1) =>
    apiRequest<EncodeFormatResponse>(`/live/encode/${deviceSerial}?channelNo=${channelNo}`),
  updateEncodeFormat: (deviceSerial: string, channelNo: number, encodeType: string) =>
    apiRequest<void>(`/live/encode/${deviceSerial}?channelNo=${channelNo}&encodeType=${encodeURIComponent(encodeType)}`, { method: 'PUT' }),
  getAacSupport: (deviceSerial: string, channelNo = 1) =>
    apiRequest<boolean>(`/live/audio/aac/${encodeURIComponent(deviceSerial)}?channelNo=${channelNo}`),
  setAacTranscode: (deviceSerial: string, channelNo: number, enable: boolean) =>
    apiRequest<void>(`/live/audio/aac/${encodeURIComponent(deviceSerial)}?channelNo=${channelNo}&enable=${enable ? '1' : '0'}`, { method: 'POST' }),
};

export const cloudAiApi = {
  listEvents: (projectId?: number, eventType?: string) => {
    const params = new URLSearchParams();
    if (projectId) params.set('projectId', String(projectId));
    if (eventType) params.set('eventType', eventType);
    return apiRequest<CloudAiEventResponse[]>(`/cloud-ai/events?${params.toString()}`);
  },
  detectHelmet: (payload: { projectId?: number; image: string; dataType?: number; deviceSerial?: string; channelNo?: number }) =>
    apiRequest<CloudAiEventResponse>('/cloud-ai/events/helmet', { method: 'POST', body: JSON.stringify(payload) }),
  detectPerson: (payload: { projectId?: number; image: string; dataType?: number; deviceSerial?: string; channelNo?: number }) =>
    apiRequest<CloudAiEventResponse>('/cloud-ai/events/person', { method: 'POST', body: JSON.stringify(payload) }),
};

export const faceApi = {
  listRecords: (projectId = 1) =>
    apiRequest<FaceRecordResponse[]>(`/face/records?projectId=${projectId}`),
  ensureCollection: (projectId = 1) =>
    apiRequest<FaceCollectionResponse>('/face/collection/ensure', {
      method: 'POST',
      body: JSON.stringify({ projectId }),
    }),
  register: (personnelId: number, image: string, extras?: Record<string, string>) =>
    apiRequest<FaceRegistrationResponse>('/face/register', {
      method: 'POST',
      body: JSON.stringify({ personnelId, image, ...extras }),
    }),
  delete: (personnelId: number) =>
    apiRequest<void>(`/face/${personnelId}`, { method: 'DELETE' }),
  search: (image: string, projectId = 1) =>
    apiRequest<FaceSearchResponse>('/face/search', {
      method: 'POST',
      body: JSON.stringify({ image, projectId }),
    }),
  compare: (image1: string, image2: string) =>
    apiRequest<FaceCompareResponse>('/face/compare', {
      method: 'POST',
      body: JSON.stringify({ image1, image2 }),
    }),
  detect: (image: string) =>
    apiRequest<FaceDetectResult>('/face/detect', {
      method: 'POST',
      body: JSON.stringify({ image }),
    }),
  identityCheck: (name: string, certificateNo: string) =>
    apiRequest<IdentityCheckResponse>('/face/identity/check', {
      method: 'POST',
      body: JSON.stringify({ name, certificateNo }),
    }),
  identityPictureCheck: (name: string, certificateNo: string, image: string) =>
    apiRequest<IdentityPictureCheckResponse>('/face/identity/picture-check', {
      method: 'POST',
      body: JSON.stringify({ name, certificateNo, image }),
    }),
};

export const faceLogApi = {
  captureRecognize: (payload: { projectId?: number; deviceSerial: string; image: string }) =>
    apiRequest<FaceRecognitionLogItem>('/face/capture-recognize', {
      method: 'POST',
      body: JSON.stringify(payload),
    }),
  list: (projectId = 1, page = 0, size = 15) =>
    apiRequest<{ content: FaceRecognitionLogItem[]; totalElements: number; totalPages: number; number: number }>(
      `/face/recognition-logs?projectId=${projectId}&page=${page}&size=${size}`,
    ),
  judge: (id: number, judgment: string) =>
    apiRequest<FaceRecognitionLogItem>(`/face/recognition-logs/${id}/judge`, {
      method: 'PUT',
      body: JSON.stringify({ judgment }),
    }),
  accuracy: (projectId = 1) =>
    apiRequest<AccuracySummary>(`/face/recognition-accuracy?projectId=${projectId}`),
};

export const detectApi = {
  fire: (image: string, projectId?: number, deviceSerial?: string) =>
    apiRequest<AiDetectionResponse>('/detect/fire', {
      method: 'POST',
      body: JSON.stringify({ image, projectId, deviceSerial }),
    }),
  fireHistory: (projectId?: number, page = 0, size = 20) =>
    apiRequest<{ content: DetectionRecordItem[]; totalElements: number; totalPages: number; number: number }>(
      '/detect/fire/history',
      { method: 'POST', body: JSON.stringify({ projectId, page, size }) },
    ),
  helmet: (image: string, projectId?: number, deviceSerial?: string) =>
    apiRequest<AiDetectionResponse>('/detect/helmet', {
      method: 'POST',
      body: JSON.stringify({ image, projectId, deviceSerial }),
    }),
  helmetHistory: (projectId?: number, page = 0, size = 20) =>
    apiRequest<{ content: DetectionRecordItem[]; totalElements: number; totalPages: number; number: number }>(
      '/detect/helmet/history',
      { method: 'POST', body: JSON.stringify({ projectId, page, size }) },
    ),
  vest: (image: string, projectId?: number, deviceSerial?: string) =>
    apiRequest<AiDetectionResponse>('/detect/vest', {
      method: 'POST',
      body: JSON.stringify({ image, projectId, deviceSerial }),
    }),
  vestHistory: (projectId?: number, page = 0, size = 20) =>
    apiRequest<{ content: DetectionRecordItem[]; totalElements: number; totalPages: number; number: number }>(
      '/detect/vest/history',
      { method: 'POST', body: JSON.stringify({ projectId, page, size }) },
    ),
  records: (params: { type?: string; projectId?: number; page?: number; size?: number }) => {
    const query = new URLSearchParams();
    if (params.type) query.set('type', params.type);
    if (params.projectId) query.set('projectId', String(params.projectId));
    query.set('page', String(params.page ?? 0));
    query.set('size', String(params.size ?? 20));
    return apiRequest<{ content: DetectionRecordItem[]; totalElements: number; totalPages: number; number: number }>(
      `/detect/records?${query.toString()}`,
    );
  },
};

export const aiModelApi = {
  // 直接通过 Vite 代理访问 Python AI 服务
  // 注意：不能用 apiRequest()，因为它会加 /api 前缀，导致路径变成 /api/ai/...
  health: async () => {
    const res = await fetch('/ai/health');
    if (!res.ok) throw new Error('AI 模型服务不可用');
    return res.json() as Promise<{ status: string; model_loaded: boolean; classes: Record<string, string> }>;
  },
  detect: async (image?: string, imageUrl?: string, conf?: number) => {
    const res = await fetch('/ai/detect', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(
        imageUrl
          ? { image_url: imageUrl, conf: conf ?? 0.5 }
          : { image: image ?? '', conf: conf ?? 0.5 },
      ),
    });
    if (!res.ok) {
      const errText = await res.text().catch(() => '');
      throw new Error(`AI 检测失败 (${res.status}): ${errText}`);
    }
    return res.json() as Promise<AiModelDetectResponse>;
  },
};

export const ezvizApi = {
  refreshToken: () =>
    apiRequest<{ status: string; message: string }>('/ezviz/token/refresh', { method: 'POST' }),
};
