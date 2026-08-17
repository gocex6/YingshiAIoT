export type AuthUser = {
  id: number | string;
  name: string;
  role: string;
  roleCode: string;
  projectId: number;
  permissions?: string[];
};

export type DeviceApi = {
  id: number;
  projectId?: number;
  areaId?: number;
  deviceSerial: string;
  deviceName: string;
  deviceType?: string;
  model?: string;
  channelCount?: number;
  onlineStatus: string;
  capabilityJson?: string;
  location?: string;
  remark?: string;
  updatedAt?: string;
};

export type DeviceSyncResult = {
  created: number;
  updated: number;
  failed: number;
  channelCreated: number;
  channelUpdated: number;
  channelFailed: number;
  message: string;
};

export type VideoPoint = {
  pointId: number;
  pointName: string;
  deviceId: number;
  deviceSerial: string;
  deviceName: string;
  channelNo: number;
  areaName?: string;
  onlineStatus: string;
  riskType?: string;
};

export type VideoAddress = {
  url: string;
  protocol: number;
  expireTime?: string;
  deviceSerial: string;
  channelNo: number;
  startTime?: string;
  endTime?: string;
};

export type PlaybackRecord = {
  id: number;
  pointId?: number;
  pointName?: string;
  deviceName: string;
  deviceSerial: string;
  recordType: string;
  startedAt: string;
  endedAt: string;
  playbackUrl?: string;
};

export type PointCapabilityResponse = {
  pointId: number;
  pointName: string;
  deviceSerial: string;
  channelNo: number;
  onlineStatus: string;
  channelStatus: string;
  deviceType: string;
  supportsSdkPlayback: boolean;
  supportsPtz: boolean;
  requiresAccessCode: boolean;
  accessCodeStatus: 'MISSING' | 'VALID' | 'EXPIRED' | 'NOT_REQUIRED';
};

export type PtzPresetResponse = {
  presetId: number;
  presetName: string;
};

export type AiEventApi = {
  id: number;
  eventNo: string;
  eventType: string;
  confidence?: number;
  eventTime: string;
  normalizedStatus: string;
  deviceName: string;
  deviceSerial: string;
  pointName?: string;
  areaName?: string;
};

export type AlarmSummary = {
  id: number;
  alarmNo: string;
  occurredAt: string;
  deviceId?: number;
  deviceName: string;
  deviceSerial: string;
  location?: string;
  areaName?: string;
  alarmType: string;
  alarmLevel: string;
  alarmStatus: string;
};

export type AlarmPage = {
  items: AlarmSummary[];
  page: number;
  size: number;
  total: number;
};

export type AlarmEvidence = {
  id: number;
  evidenceType: string;
  evidenceUrl?: string;
  thumbnailUrl?: string;
  bboxJson?: string;
  source: string;
};

export type DisposalLog = {
  id: number;
  actionType: string;
  actionNote?: string;
  attachmentJson?: string;
  operatedAt: string;
  operatorName?: string;
};

export type AlarmDetailData = {
  id: number;
  alarmNo: string;
  alarmTitle?: string;
  alarmType: string;
  alarmLevel: string;
  alarmStatus: string;
  occurredAt: string;
  deviceId?: number;
  deviceName: string;
  deviceSerial: string;
  pointId?: number;
  pointName?: string;
  location?: string;
  areaName?: string;
  confidence?: number;
  rawPayload?: string;
  evidences: AlarmEvidence[];
  disposalLogs: DisposalLog[];
};

export type AiRule = {
  id: number;
  policyCode?: string;
  policyName: string;
  detectType: string;
  threshold: number;
  alarmLevel: string;
  cooldownSeconds: number;
  status: 'ENABLED' | 'DISABLED';
  targetType: 'DEVICE' | 'AREA';
  targetId: number;
  targetName?: string;
};

export type AuditLogApi = {
  id: number;
  projectId?: number;
  moduleName: string;
  operationType: string;
  operationDesc: string;
  operatorUserId?: number;
  operatorName?: string;
  resultStatus: string;
  auditedAt: string;
};

export type Summary = {
  todayAlarmCount: number;
  pendingCount: number;
  processedCount: number;
  overdueCount: number;
  deviceOnlineRate: number;
  onlineDeviceCount: number;
  totalDeviceCount: number;
};

export type Trend = {
  date: string;
  alarmCount: number;
  criticalCount: number;
  processedCount: number;
};

export type Distribution = {
  alarmType: string;
  alarmTypeName: string;
  count: number;
  ratio: number;
};

export type Ranking = {
  rank: number;
  deviceName: string;
  areaName: string;
  alarmCount: number;
  pendingCount: number;
  highestLevel: string;
  lastAlarmTime?: string;
};

export type Personnel = {
  id: number;
  projectId: number;
  teamId?: number;
  teamName?: string;
  userId?: number;
  personnelNo: string;
  name: string;
  phone?: string;
  roleType: string;
  certificateNo?: string;
  status: string;
};

export type TeamApi = {
  id: number;
  projectId: number;
  teamCode: string;
  teamName: string;
  leaderName?: string;
  leaderPhone?: string;
  status: string;
};

export type AreaApi = {
  id: number;
  projectId: number;
  parentId?: number;
  areaCode: string;
  areaName: string;
  riskLevel: string;
  description?: string;
  status: string;
  children?: AreaApi[];
};

export type FenceApi = {
  id: number;
  projectId: number;
  areaId: number;
  areaName?: string;
  fenceCode: string;
  fenceName: string;
  riskType: string;
  geometryJson: string;
  status: string;
};

export type SystemUser = {
  id: number;
  username: string;
  displayName: string;
  phone?: string;
  email?: string;
  userType: string;
  status: string;
  roleCodes: string[];
};

export type RoleApi = {
  id: number;
  roleCode: string;
  roleName: string;
  description?: string;
  permissionCodes: string[];
};

export type PermissionApi = {
  id: number;
  permissionCode: string;
  permissionName: string;
  resourceType?: string;
};

export type NotificationApi = {
  id: number;
  projectId: number;
  alarmId?: number;
  receiverUserId: number;
  receiverName?: string;
  channel: string;
  title: string;
  content: string;
  sendStatus: string;
  failureReason?: string;
  sentAt?: string;
  readAt?: string;
};

export type UnreadCountApi = {
  unreadCount: number;
};

export type MessageTemplateApi = {
  id: number;
  templateCode: string;
  templateName: string;
  channel: string;
  titleTemplate: string;
  contentTemplate: string;
  status: string;
};

export type DeviceCapabilityResponse = Record<string, unknown>;

export type DeviceStatusResponse = {
  privacyStatus?: number;
  pirStatus?: number;
  alarmSoundMode?: number;
  batteryStatus?: number;
  diskState?: string;
  cloudStatus?: number;
  signal?: number;
  netAddress?: string;
  cloudType?: string;
};

export type DeviceSupportResponse = {
  model: string;
  version: string;
  isSupport: boolean;
};

export type ChannelResponse = {
  channelNo: number;
  channelName: string;
  channelStatus: string;
  ptzCapable: boolean;
  encryptCapable: boolean;
};

export type EventClipResponse = {
  sourceType: string;
  url: string;
  startTime: string;
  endTime: string;
  cached: boolean;
  expiresAt?: string;
};

export type TrafficSummaryResponse = {
  totalTraffic?: number;
  dailyTraffic?: number;
  monthlyTraffic?: number;
};

export type TrafficDetailResponse = {
  date?: string;
  traffic?: number;
  deviceCount?: number;
};

export type ConcurrencyConfigResponse = {
  maxLiveCount?: number;
  usedCount?: number;
};

export type EncodeFormatResponse = {
  videoCode?: number;
  encodeType?: string;
};

export type DeviceVersionResponse = {
  deviceSerial: string;
  currentVersion: string;
  latestVersion: string;
};

export type AuthorizationResponse = {
  deviceSerial: string;
  mode: string;
  status: string;
};

export type ConsumerCreateResponse = {
  consumerId: string;
  consumerName: string;
  status: string;
};

export type ConsumerListResponse = {
  groups: string[];
  note: string;
};

export type PtzPresetCreateResponse = {
  presetId: number;
  presetName: string;
  pointId: number;
};

export type AlarmSyncResponse = {
  processed: number;
  duplicates: number;
  unmatched: number;
  failed: number;
  message: string;
};

export type CloudAiEventResponse = {
  id: number;
  projectId: number;
  deviceId?: number;
  pointId?: number;
  eventType: string;
  serviceType: string;
  confidence?: number;
  eventTime: string;
  sourceUrl?: string;
  rawPayload?: string;
  normalizedStatus: string;
};

export type FaceCollectionResponse = {
  collectionId: string;
  collectionName: string;
  collectionDesc: string;
};

export type FaceRecordResponse = {
  id: number;
  faceId: string;
  personnelId: number | null;
  faceName: string;
  personnelName: string | null;
  imageBase64: string;
  status: string;
  createdAt: string;
};

export type FaceRegistrationResponse = {
  faceId: string;
};

export type FaceSearchResult = {
  faceId: string;
  name: string;
  similarity: number;
};

export type FaceSearchResponse = {
  results: FaceSearchResult[];
  matched: boolean;
};

export type FaceCompareResponse = {
  similarity: number;
  samePerson: boolean;
};

export type FaceDetectResult = {
  faceCount: number;
  imageWidth: number;
  imageHeight: number;
};

export type IdentityCheckResponse = {
  passed: boolean;
  message: string;
};

export type IdentityPictureCheckResponse = {
  passed: boolean;
  similarity: number;
  message: string;
};

export type AiDetectionRequest = {
  image: string;
  deviceSerial?: string;
  projectId?: number;
};

export type AiDetectionResponse = {
  detected: boolean;
  detectionType: string;
  targetCount: number;
  rawResultJson?: string;
  recordId: number;
};

export type DetectionRecordItem = {
  id: number;
  detectionType: string;
  projectId: number;
  deviceSerial?: string;
  violationCount: number;
  status: string;
  detectedAt: string;
};

export type AiRuleRequest = {
  policyName: string;
  detectType: string;
  threshold: number;
  alarmLevel: string;
  cooldownSeconds: number;
  targetType: 'DEVICE' | 'AREA';
  targetId: number;
  status: 'ENABLED' | 'DISABLED';
};

export type PersonnelRequest = {
  projectId: number;
  teamId?: number;
  userId?: number;
  personnelNo: string;
  name: string;
  phone?: string;
  roleType: string;
  certificateNo?: string;
  status: string;
};

export type TeamRequest = {
  projectId: number;
  teamCode: string;
  teamName: string;
  leaderName?: string;
  leaderPhone?: string;
  status: string;
};

export type AreaRequest = {
  projectId: number;
  parentId?: number;
  areaCode: string;
  areaName: string;
  riskLevel: string;
  description?: string;
  status: string;
};

export type FenceRequest = {
  projectId: number;
  areaId: number;
  fenceCode: string;
  fenceName: string;
  riskType: string;
  geometryJson: string;
  status: string;
};

export type SystemUserRequest = {
  username: string;
  password?: string;
  displayName: string;
  phone?: string;
  email?: string;
  userType: string;
  status: string;
  roleCodes?: string[];
};

export type MessageTemplateRequest = {
  templateCode: string;
  templateName: string;
  channel: string;
  titleTemplate: string;
  contentTemplate: string;
  status: string;
};

export type LiveRecordItem = Record<string, unknown>;

export type CreateStreamRequest = {
  deviceSerial: string;
  startTime: string;
  endTime: string;
  channelNo?: number;
  accessType?: number;
  enableRecord?: boolean;
  recordSpaceId?: string;
  recordDuration?: number;
  recordFormat?: number;
  delayTime?: number;
};

export type FaceRecognitionLogItem = {
  id: number;
  projectId: number;
  deviceSerial?: string;
  channelNo: number;
  captureUrl: string;
  recognizedName?: string;
  faceId?: string;
  similarity: number;
  adminJudgment: 'CORRECT' | 'INCORRECT' | 'PENDING';
  errorNote?: string;
  judgedBy?: number;
  judgedAt?: string;
  createdAt: string;
  rawResponseJson?: string;
};

export type AiModelDetection = {
  class: string;
  conf: number;
  bbox: [number, number, number, number];
};

export type AiModelDetectResponse = {
  detections: AiModelDetection[];
  count: number;
  inference_ms: number;
  image_width: number;
  image_height: number;
};

export type AccuracySummary = {
  totalRecognitions: number;
  reviewedCount: number;
  correctCount: number;
  incorrectCount: number;
  pendingCount: number;
  accuracyRate: number;
  avgSimilarity: number;
};
