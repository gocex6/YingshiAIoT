import { lazy, Suspense } from 'react';
import { BrowserRouter, Navigate, Outlet, Route, Routes } from 'react-router-dom';
import { Panel, SectionTitle } from './components/ui';
import PermissionGuard from './components/PermissionGuard';
import { useAuth } from './hooks/useAuth';
import AppLayout from './layouts/AppLayout';

const LoginPage = lazy(() => import('./pages/LoginPage'));
const DashboardPage = lazy(() => import('./pages/DashboardPage'));
const DevicesPage = lazy(() => import('./pages/DevicesPage'));
const DeviceDetailPage = lazy(() => import('./pages/DeviceDetailPage'));
const DeviceOnboardingPage = lazy(() => import('./pages/DeviceOnboardingPage'));
const PreviewPage = lazy(() => import('./pages/PreviewPage'));
const PlaybackPage = lazy(() => import('./pages/PlaybackPage'));
const LiveStreamPage = lazy(() => import('./pages/LiveStreamPage'));
const AiEventsPage = lazy(() => import('./pages/AiEventsPage'));
const AlarmsPage = lazy(() => import('./pages/AlarmsPage'));
const AlarmDetailPage = lazy(() => import('./pages/AlarmDetailPage'));
const WorkflowPage = lazy(() => import('./pages/WorkflowPage'));
const AlarmConsumerPage = lazy(() => import('./pages/AlarmConsumerPage'));
const LiveStreamDashboardPage = lazy(() => import('./pages/LiveStreamDashboardPage'));
const CloudAiEventsPage = lazy(() => import('./pages/CloudAiEventsPage'));
const FaceRecognitionPage = lazy(() => import('./pages/FaceRecognitionPage'));
const FaceRecognitionLogPage = lazy(() => import('./pages/FaceRecognitionLogPage'));
const AIDetectionPage = lazy(() => import('./pages/AIDetectionPage'));
const TrafficAnalysisPage = lazy(() => import('./pages/TrafficAnalysisPage'));
const PeoplePage = lazy(() => import('./pages/PeoplePage'));
const SettingsPage = lazy(() => import('./pages/SettingsPage'));

function PageFallback() {
  return (
    <Panel className="p-6">
      <SectionTitle title="加载中" desc="正在载入页面模块。" />
    </Panel>
  );
}

function ProtectedShell({ onLogout }: { onLogout: () => void }) {
  return (
    <AppLayout onLogout={onLogout}>
      <Suspense fallback={<PageFallback />}>
        <PermissionGuard>
          <Outlet />
        </PermissionGuard>
      </Suspense>
    </AppLayout>
  );
}

export default function App() {
  const { user, authReady, login, logout } = useAuth();

  if (!authReady) {
    return <PageFallback />;
  }

  return (
    <BrowserRouter>
      <Suspense fallback={<PageFallback />}>
        <Routes>
          <Route path="/login" element={!user ? <LoginPage onLogin={login} /> : <Navigate to="/dashboard" replace />} />
          <Route path="/" element={user ? <ProtectedShell onLogout={logout} /> : <Navigate to="/login" replace />}>
            <Route index element={<Navigate to="/dashboard" replace />} />
            <Route path="dashboard" element={<DashboardPage />} />
            <Route path="devices">
              <Route index element={<Navigate to="list" replace />} />
              <Route path="onboarding" element={<DeviceOnboardingPage />} />
              <Route path="detail/:deviceId" element={<DeviceDetailPage />} />
              <Route path=":section" element={<DevicesPage />} />
            </Route>
            <Route path="video">
              <Route index element={<Navigate to="preview" replace />} />
              <Route path="preview" element={<PreviewPage />} />
              <Route path="ai-detect" element={<AIDetectionPage />} />
              <Route path="playback" element={<PlaybackPage />} />
              <Route path="live-streams" element={<LiveStreamDashboardPage />} />
              <Route path="live-streams/manage" element={<LiveStreamPage />} />
              <Route path="traffic" element={<TrafficAnalysisPage />} />
            </Route>
            <Route path="ai-events" element={<AiEventsPage />} />
            <Route path="cloud-ai" element={<CloudAiEventsPage />} />
            <Route path="face-recognition" element={<FaceRecognitionPage />} />
            <Route path="face-logs" element={<FaceRecognitionLogPage />} />
            <Route path="alarms">
              <Route index element={<AlarmsPage />} />
              <Route path="consumers" element={<AlarmConsumerPage />} />
              <Route path=":alarmId" element={<AlarmDetailPage />} />
            </Route>
            <Route path="workflow" element={<WorkflowPage />} />
            <Route path="people">
              <Route index element={<Navigate to="personnel" replace />} />
              <Route path=":section" element={<PeoplePage />} />
            </Route>
            <Route path="settings">
              <Route index element={<Navigate to="users" replace />} />
              <Route path=":section" element={<SettingsPage />} />
            </Route>
          </Route>
          <Route path="*" element={<Navigate to={user ? '/dashboard' : '/login'} replace />} />
        </Routes>
      </Suspense>
    </BrowserRouter>
  );
}
