import { Navigate } from 'react-router-dom'
import { useAuth } from '../contexts/AuthContext'
import { PageState } from './PageState'

export function ProtectedRoute({ children, roles }) {
  const { authLoading, currentUser } = useAuth()

  if (authLoading) {
    return <PageState title="Завантаження профілю" />
  }

  if (!currentUser) {
    return <Navigate to="/login" replace />
  }

  if (roles && !roles.includes(currentUser.role)) {
    return (
      <PageState
        title="Доступ закритий"
        message="Ця дія доступна тільки користувачу з відповідною роллю."
      />
    )
  }

  return children
}

