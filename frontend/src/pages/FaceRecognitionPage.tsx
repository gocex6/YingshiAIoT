import { useEffect, useState } from 'react';
import { Camera, Search, Upload, UserPlus, Users, Fingerprint, ShieldCheck } from 'lucide-react';
import { faceApi } from '../lib/api';
import type {
  FaceCollectionResponse,
  FaceCompareResponse,
  FaceRecordResponse,
  FaceDetectResult,
  FaceRegistrationResponse,
  FaceSearchResponse,
  IdentityCheckResponse,
  IdentityPictureCheckResponse,
} from '../types';
import {
  Button,
  DataTable,
  ErrorBanner,
  Field,
  Input,
  Panel,
  SectionTitle,
  Tag,
  Tabs,
  Toolbar,
} from '../components/ui';

type FaceTab = 'collection' | 'register' | 'search' | 'compare' | 'detect' | 'identity';

const tabItems = [
  { key: 'collection', label: '人脸库' },
  { key: 'register', label: '人脸注册' },
  { key: 'search', label: '人脸搜索' },
  { key: 'compare', label: '人脸对比' },
  { key: 'detect', label: '人脸检测' },
  { key: 'identity', label: '身份核验' },
];

function ResultCard({ title, children }: { title: string; children: React.ReactNode }) {
  return (
    <Panel className="p-5">
      <SectionTitle title={title} />
      <div className="mt-4 space-y-2">{children}</div>
    </Panel>
  );
}

export default function FaceRecognitionPage() {
  const [tab, setTab] = useState<FaceTab>('collection');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  // Collection
  const [collection, setCollection] = useState<FaceCollectionResponse | null>(null);
  const [faceRecords, setFaceRecords] = useState<FaceRecordResponse[]>([]);

  useEffect(() => {
    if (tab === 'collection') {
      faceApi.listRecords().then(setFaceRecords).catch(() => {});
    }
  }, [tab]);

  // Register
  const [regPersonnelId, setRegPersonnelId] = useState('');
  const [regImage, setRegImage] = useState('');
  const [regPreview, setRegPreview] = useState('');
  const [regResult, setRegResult] = useState<FaceRegistrationResponse | null>(null);

  // Search
  const [searchImage, setSearchImage] = useState('');
  const [searchPreview, setSearchPreview] = useState('');
  const [searchResult, setSearchResult] = useState<FaceSearchResponse | null>(null);

  // Compare
  const [cmpImage1, setCmpImage1] = useState('');
  const [cmpImage2, setCmpImage2] = useState('');
  const [cmpResult, setCmpResult] = useState<FaceCompareResponse | null>(null);

  // Detect
  const [detectImage, setDetectImage] = useState('');
  const [detectResult, setDetectResult] = useState<FaceDetectResult | null>(null);

  // Identity
  const [idName, setIdName] = useState('');
  const [idCertNo, setIdCertNo] = useState('');
  const [idImage, setIdImage] = useState('');
  const [idCheckResult, setIdCheckResult] = useState<IdentityCheckResponse | null>(null);
  const [idPicCheckResult, setIdPicCheckResult] = useState<IdentityPictureCheckResponse | null>(null);

  const wrap = async (fn: () => Promise<void>) => {
    setError('');
    setLoading(true);
    try {
      await fn();
    } catch (e) {
      setError((e as Error).message);
    } finally {
      setLoading(false);
    }
  };

  const handleEnsureCollection = () => wrap(async () => {
    setCollection(await faceApi.ensureCollection());
  });

  const handleRegister = () => wrap(async () => {
    if (!regPersonnelId || !regImage) { setError('请填写人员ID和人脸图片URL'); return; }
    setRegResult(null);
    setRegResult(await faceApi.register(Number(regPersonnelId), regImage.trim()));
  });

  const handleSearch = () => wrap(async () => {
    if (!searchImage) { setError('请上传或填写人脸图片'); return; }
    setSearchResult(null);
    setSearchResult(await faceApi.search(searchImage.trim()));
  });

  const handleCompare = () => wrap(async () => {
    if (!cmpImage1 || !cmpImage2) { setError('请填写两张人脸图片URL'); return; }
    setCmpResult(null);
    setCmpResult(await faceApi.compare(cmpImage1.trim(), cmpImage2.trim()));
  });

  const handleDetect = () => wrap(async () => {
    if (!detectImage) { setError('请填写图片URL'); return; }
    setDetectResult(null);
    setDetectResult(await faceApi.detect(detectImage.trim()));
  });

  const handleIdCheck = () => wrap(async () => {
    if (!idName || !idCertNo) { setError('请填写姓名和身份证号'); return; }
    setIdCheckResult(null);
    setIdCheckResult(await faceApi.identityCheck(idName.trim(), idCertNo.trim()));
  });

  const handleIdPicCheck = () => wrap(async () => {
    if (!idName || !idCertNo || !idImage) { setError('请填写姓名、身份证号和人脸图片URL'); return; }
    setIdPicCheckResult(null);
    setIdPicCheckResult(await faceApi.identityPictureCheck(idName.trim(), idCertNo.trim(), idImage.trim()));
  });

  return (
    <div className="space-y-5">
      <Toolbar>
        <SectionTitle title="人脸识别" desc="萤石 AI 人脸库管理、注册、搜索、对比、检测与身份核验。" />
      </Toolbar>
      <ErrorBanner message={error} />

      <Tabs value={tab} onChange={(v) => setTab(v as FaceTab)} items={tabItems} />

      {/* ===== 人脸库管理 ===== */}
      {tab === 'collection' && (
        <div className="space-y-6">
          <Panel className="p-5">
            <SectionTitle title="人脸库管理" desc="管理项目关联的萤石人脸集合。" />
            <div className="mt-6 space-y-4">
              <Button tone="primary" icon={<Users size={16} />} loading={loading} onClick={() => { void handleEnsureCollection(); }}>
                确保人脸集合存在
              </Button>
              {collection && (
                <ResultCard title="人脸集合信息">
                  <Field label="集合ID"><div className="text-sm font-mono text-slate-900">{collection.collectionId}</div></Field>
                  <Field label="集合名称"><div className="text-sm text-slate-700">{collection.collectionName}</div></Field>
                  <Field label="描述"><div className="text-sm text-slate-500">{collection.collectionDesc}</div></Field>
                </ResultCard>
              )}
            </div>
          </Panel>

          <Panel className="p-5">
            <SectionTitle title="已注册人脸" desc={`共 ${faceRecords.length} 人`} />
            <div className="mt-4">
              {faceRecords.length === 0 ? (
                <div className="py-8 text-center text-sm text-slate-400">暂无人脸记录，请先到「人脸注册」标签录入</div>
              ) : (
                <div className="grid grid-cols-3 gap-4">
                  {faceRecords.map((r) => (
                    <div key={r.id} className="rounded-lg border border-slate-200 p-3">
                      {r.imageBase64 ? (
                        <img src={r.imageBase64} alt={r.faceName} className="mb-2 h-32 w-full rounded-md object-cover" />
                      ) : (
                        <div className="mb-2 flex h-32 w-full items-center justify-center rounded-md bg-slate-100 text-xs text-slate-400">无照片</div>
                      )}
                      <div className="text-sm font-semibold text-slate-800">{r.faceName}</div>
                      {r.personnelName && (
                        <div className="text-xs text-slate-500">关联人员: {r.personnelName} (ID:{r.personnelId})</div>
                      )}
                      <div className="mt-1 flex items-center gap-2">
                        <Tag tone={r.status === 'ACTIVE' ? 'success' : 'neutral'}>{r.status === 'ACTIVE' ? '已激活' : r.status}</Tag>
                        <span className="text-xs text-slate-400 font-mono truncate" title={r.faceId}>{(r.faceId ?? '').slice(0, 12)}...</span>
                      </div>
                    </div>
                  ))}
                </div>
              )}
            </div>
          </Panel>
        </div>
      )}

      {/* ===== 人脸注册 ===== */}
      {tab === 'register' && (
        <div className="grid grid-cols-2 gap-6">
          <Panel className="p-5">
            <SectionTitle title="注册工人人脸" desc="将工人人脸注册到萤石人脸库。" />
            <div className="mt-4 space-y-4">
              <Field label="人员 ID">
                <Input placeholder="输入系统中的人员 ID" value={regPersonnelId} onChange={(e) => setRegPersonnelId(e.target.value)} className="w-full" />
              </Field>
              <Field label="人脸图片">
                <div className="flex items-center gap-3">
                  <label className="inline-flex cursor-pointer items-center gap-1.5 rounded-md border border-slate-200 px-3 py-1.5 text-sm text-slate-600 hover:bg-slate-50 transition">
                    <Upload size={14} />
                    <span>本地上传</span>
                    <input
                      type="file"
                      accept="image/*"
                      className="hidden"
                      onChange={(e) => {
                        const file = e.target.files?.[0];
                        if (!file) return;
                        const reader = new FileReader();
                        reader.onload = () => {
                          const base64 = reader.result as string;
                          setRegImage(base64);
                          setRegPreview(base64);
                        };
                        reader.readAsDataURL(file);
                      }}
                    />
                  </label>
                  <span className="text-xs text-slate-400">或粘贴 Base64 / URL 到下方</span>
                </div>
                <Input
                  placeholder="https://example.com/face.jpg 或 Base64"
                  value={regImage}
                  onChange={(e) => { setRegImage(e.target.value); setRegPreview(''); }}
                  className="w-full mt-2"
                />
              </Field>
              {regPreview && (
                <div className="rounded-md border border-slate-200 p-2">
                  <img src={regPreview} alt="预览" className="max-h-40 rounded" />
                </div>
              )}
              <Button tone="primary" icon={<UserPlus size={16} />} loading={loading} onClick={() => { void handleRegister(); }}>
                注册人脸
              </Button>
            </div>
          </Panel>
          {regResult && (
            <ResultCard title="注册结果">
              <Field label="Face ID"><div className="text-sm font-mono text-emerald-700">{regResult.faceId}</div></Field>
              <Tag tone="success">注册成功</Tag>
            </ResultCard>
          )}
        </div>
      )}

      {/* ===== 人脸搜索 (1:N) ===== */}
      {tab === 'search' && (
        <div className="grid grid-cols-2 gap-6">
          <Panel className="p-5">
            <SectionTitle title="人脸搜索 (1:N)" desc="搜索人脸库中匹配的工人身份。" />
            <div className="mt-4 space-y-4">
              <Field label="人脸图片">
                <div className="flex items-center gap-3">
                  <label className="inline-flex cursor-pointer items-center gap-1.5 rounded-md border border-slate-200 px-3 py-1.5 text-sm text-slate-600 hover:bg-slate-50 transition">
                    <Upload size={14} />
                    <span>本地上传</span>
                    <input
                      type="file"
                      accept="image/*"
                      className="hidden"
                      onChange={(e) => {
                        const file = e.target.files?.[0];
                        if (!file) return;
                        const reader = new FileReader();
                        reader.onload = () => {
                          const base64 = reader.result as string;
                          setSearchImage(base64);
                          setSearchPreview(base64);
                        };
                        reader.readAsDataURL(file);
                      }}
                    />
                  </label>
                  <span className="text-xs text-slate-400">或粘贴 Base64 / URL 到下方</span>
                </div>
                <Input
                  placeholder="https://example.com/face.jpg 或 Base64"
                  value={searchImage}
                  onChange={(e) => { setSearchImage(e.target.value); setSearchPreview(''); }}
                  className="w-full mt-2"
                />
              </Field>
              {searchPreview && (
                <div className="rounded-md border border-slate-200 p-2">
                  <img src={searchPreview} alt="预览" className="max-h-40 rounded" />
                </div>
              )}
              <Button tone="primary" icon={<Search size={16} />} loading={loading} onClick={() => { void handleSearch(); }}>
                搜索识别
              </Button>
            </div>
          </Panel>
          {searchResult && (
            <ResultCard title={searchResult.matched ? '匹配成功' : '未匹配'}>
              {searchResult.results.length > 0 ? (
                <DataTable
                  columns={['Face ID', '姓名', '相似度']}
                  rows={searchResult.results.map((r) => [r.faceId, r.name, (r.similarity * 100).toFixed(1) + '%'])}
                />
              ) : (
                <div className="text-sm text-slate-400">未找到匹配的人脸</div>
              )}
            </ResultCard>
          )}
        </div>
      )}

      {/* ===== 人脸对比 (1:1) ===== */}
      {tab === 'compare' && (
        <div className="grid grid-cols-2 gap-6">
          <Panel className="p-5">
            <SectionTitle title="人脸对比 (1:1)" desc="比对两张人脸的相似度。" />
            <div className="mt-4 space-y-4">
              <Field label="人脸图片 1 URL">
                <Input placeholder="第一张人脸图片 URL" value={cmpImage1} onChange={(e) => setCmpImage1(e.target.value)} className="w-full" />
              </Field>
              <Field label="人脸图片 2 URL">
                <Input placeholder="第二张人脸图片 URL" value={cmpImage2} onChange={(e) => setCmpImage2(e.target.value)} className="w-full" />
              </Field>
              <Button tone="primary" icon={<Fingerprint size={16} />} loading={loading} onClick={() => { void handleCompare(); }}>
                开始对比
              </Button>
            </div>
          </Panel>
          {cmpResult && (
            <ResultCard title="对比结果">
              <Field label="相似度">
                <span className="text-lg font-bold text-slate-900">{(cmpResult.similarity * 100).toFixed(1)}%</span>
              </Field>
              <Field label="同一人">
                <Tag tone={cmpResult.samePerson ? 'success' : 'warning'}>
                  {cmpResult.samePerson ? '是' : '否'}
                </Tag>
              </Field>
            </ResultCard>
          )}
        </div>
      )}

      {/* ===== 人脸检测 ===== */}
      {tab === 'detect' && (
        <div className="grid grid-cols-2 gap-6">
          <Panel className="p-5">
            <SectionTitle title="人脸检测" desc="检测图片中的人脸数量。" />
            <div className="mt-4 space-y-4">
              <Field label="图片 URL">
                <Input placeholder="输入待检测图片 URL" value={detectImage} onChange={(e) => setDetectImage(e.target.value)} className="w-full" />
              </Field>
              <Button tone="primary" icon={<Camera size={16} />} loading={loading} onClick={() => { void handleDetect(); }}>
                检测人脸
              </Button>
            </div>
          </Panel>
          {detectResult && (
            <ResultCard title="检测结果">
              <Field label="人脸数量"><span className="text-2xl font-bold text-[#1F4E79]">{detectResult.faceCount}</span></Field>
              <Field label="图片宽度"><div className="text-sm text-slate-700">{detectResult.imageWidth} px</div></Field>
              <Field label="图片高度"><div className="text-sm text-slate-700">{detectResult.imageHeight} px</div></Field>
            </ResultCard>
          )}
        </div>
      )}

      {/* ===== 身份核验 ===== */}
      {tab === 'identity' && (
        <div className="space-y-6">
          <div className="grid grid-cols-2 gap-6">
            <Panel className="p-5">
              <SectionTitle title="身份证二要素认证" desc="验证姓名与身份证号是否一致。" />
              <div className="mt-4 space-y-4">
                <Field label="姓名"><Input placeholder="真实姓名" value={idName} onChange={(e) => setIdName(e.target.value)} className="w-full" /></Field>
                <Field label="身份证号"><Input placeholder="18 位身份证号" value={idCertNo} onChange={(e) => setIdCertNo(e.target.value)} className="w-full" /></Field>
                <Button tone="primary" icon={<ShieldCheck size={16} />} loading={loading} onClick={() => { void handleIdCheck(); }}>
                  二要素认证
                </Button>
              </div>
            </Panel>
            {idCheckResult && (
              <ResultCard title="认证结果">
                <Field label="核验结果">
                  <Tag tone={idCheckResult.passed ? 'success' : 'danger'}>
                    {idCheckResult.passed ? '通过' : '未通过'}
                  </Tag>
                </Field>
                <Field label="说明"><div className="text-sm text-slate-600">{idCheckResult.message}</div></Field>
              </ResultCard>
            )}
          </div>

          <div className="grid grid-cols-2 gap-6">
            <Panel className="p-5">
              <SectionTitle title="身份证 + 人像核验" desc="验证姓名、身份证号与人脸照片的一致性。" />
              <div className="mt-4 space-y-4">
                <div className="grid grid-cols-2 gap-3">
                  <Field label="姓名"><Input placeholder="真实姓名" value={idName} onChange={(e) => setIdName(e.target.value)} className="w-full" /></Field>
                  <Field label="身份证号"><Input placeholder="18 位身份证号" value={idCertNo} onChange={(e) => setIdCertNo(e.target.value)} className="w-full" /></Field>
                </div>
                <Field label="人脸图片 URL"><Input placeholder="人脸照片 URL 或 Base64" value={idImage} onChange={(e) => setIdImage(e.target.value)} className="w-full" /></Field>
                <Button tone="primary" icon={<Camera size={16} />} loading={loading} onClick={() => { void handleIdPicCheck(); }}>
                  人证核验
                </Button>
              </div>
            </Panel>
            {idPicCheckResult && (
              <ResultCard title="核验结果">
                <Field label="核验结果">
                  <Tag tone={idPicCheckResult.passed ? 'success' : 'danger'}>
                    {idPicCheckResult.passed ? '通过' : '未通过'}
                  </Tag>
                </Field>
                <Field label="人脸相似度">
                  <span className="text-lg font-bold text-slate-900">{(idPicCheckResult.similarity * 100).toFixed(1)}%</span>
                </Field>
                <Field label="说明"><div className="text-sm text-slate-600">{idPicCheckResult.message}</div></Field>
              </ResultCard>
            )}
          </div>
        </div>
      )}
    </div>
  );
}
