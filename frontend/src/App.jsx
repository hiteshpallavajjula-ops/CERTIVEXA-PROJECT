import { Navigate, Route, Routes } from 'react-router-dom'
import AppShell from './components/AppShell'
import {
  ApplicationsPage,
  AdminPage,
  CertificatesPage,
  DashboardPage,
  DetailPage,
  LandingPage,
  LoginPage,
  NewApplicationPage,
  ProfilePage,
  RegisterPage,
  SimplePage,
  VerifyPage
} from './pages'
import { Protected } from './pages/legacyPages'
import { useAuth } from './context/AuthContext'

function ProtectedPage({ children, admin = false }) {
  return <Protected admin={admin}><AppShell>{children}</AppShell></Protected>
}

function RoleAwareDashboard() {
  const { isAdmin } = useAuth()
  return isAdmin ? <AdminPage /> : <DashboardPage />
}

function UserOnlyPage({ children }) {
  const { isAdmin } = useAuth()
  return isAdmin ? <Navigate to="/admin" replace /> : children
}

export default function App() {
  return <Routes>
    <Route path="/" element={<LandingPage />} />
    <Route path="/login" element={<LoginPage />} />
    <Route path="/register" element={<RegisterPage />} />
    <Route path="/verify" element={<VerifyPage />} />
    <Route path="/unauthorized" element={<SimplePage title="Access denied" text="Your account does not have permission to view this area." link="/" label="Return home" />} />
    <Route path="/dashboard" element={<ProtectedPage><RoleAwareDashboard /></ProtectedPage>} />
    <Route path="/applications" element={<ProtectedPage><ApplicationsPage /></ProtectedPage>} />
    <Route path="/applications/new" element={<ProtectedPage><UserOnlyPage><NewApplicationPage /></UserOnlyPage></ProtectedPage>} />
    <Route path="/applications/:id" element={<ProtectedPage><DetailPage type="application" /></ProtectedPage>} />
    <Route path="/certificates" element={<ProtectedPage><CertificatesPage /></ProtectedPage>} />
    <Route path="/certificates/:id" element={<ProtectedPage><DetailPage type="certificate" /></ProtectedPage>} />
    <Route path="/profile" element={<ProtectedPage><ProfilePage /></ProtectedPage>} />
    <Route path="/admin" element={<ProtectedPage admin><AdminPage /></ProtectedPage>} />
    <Route path="*" element={<SimplePage title="Page not found" text="The page you requested does not exist." link="/" label="Return home" />} />
  </Routes>
}
