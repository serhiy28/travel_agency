import { HashRouter, Navigate, Route, Routes } from 'react-router-dom'
import { AuthProvider } from './contexts/AuthContext'
import { Header } from './components/Header'
import { ProtectedRoute } from './components/ProtectedRoute'
import {
  CatalogPage,
  LoginPage,
  RegisterPage,
  DashboardPage,
  VoucherFormPage,
} from './pages'
import './App.css'


function App() {
  return (
    <HashRouter>
      <AuthProvider>
        <AppShell />
      </AuthProvider>
    </HashRouter>
  )
}

function AppShell() {
  return (
    <div className="app-shell">
      <Header />
      <main>
        <Routes>
          <Route path="/" element={<CatalogPage />} />
          <Route path="/login" element={<LoginPage />} />
          <Route path="/register" element={<RegisterPage />} />
          <Route
            path="/dashboard"
            element={
              <ProtectedRoute>
                <DashboardPage />
              </ProtectedRoute>
            }
          />
          <Route
            path="/admin/vouchers/new"
            element={
              <ProtectedRoute roles={['ADMIN']}>
                <VoucherFormPage />
              </ProtectedRoute>
            }
          />
          <Route
            path="/admin/vouchers/:voucherId/edit"
            element={
              <ProtectedRoute roles={['ADMIN']}>
                <VoucherFormPage />
              </ProtectedRoute>
            }
          />
          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </main>
    </div>
  )
}


export default App
