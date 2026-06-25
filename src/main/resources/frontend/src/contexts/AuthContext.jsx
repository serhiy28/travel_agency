import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react'
import { api, getErrorMessage, unwrap } from '../api/client'
import { useUsers } from '../api/hooks'

const AuthContext = createContext(null)

export function AuthProvider({ children }) {
  const [token, setToken] = useState(() => localStorage.getItem('accessToken'))
  const [currentUser, setCurrentUser] = useState(null)
  const [authLoading, setAuthLoading] = useState(Boolean(token))
  const users = useUsers()

  const logout = useCallback(() => {
    localStorage.removeItem('accessToken')
    setToken(null)
    setCurrentUser(null)
    setAuthLoading(false)
  }, [])

  const loadCurrentUser = useCallback(async ({ silent = false } = {}) => {
    const storedToken = localStorage.getItem('accessToken')

    if (!storedToken) {
      logout()
      return null
    }

    if (!silent) {
      setAuthLoading(true)
    }

    try {
      const user = unwrap(await api.get('/users/me'))
      setCurrentUser(user)
      setToken(storedToken)
      return user
    } catch {
      logout()
      return null
    } finally {
      if (!silent) {
        setAuthLoading(false)
      }
    }
  }, [logout])

  useEffect(() => {
    loadCurrentUser()
  }, [loadCurrentUser])

  const login = useCallback(async (credentials) => {
    const auth = unwrap(await api.post('/auth/login', credentials))
    localStorage.setItem('accessToken', auth.accessToken)
    setToken(auth.accessToken)
    const user = unwrap(await api.get('/users/me'))
    setCurrentUser(user)
    return user
  }, [])

  const register = useCallback(async (payload) => {
    return unwrap(await api.post('/auth/register', payload))
  }, [])

  const value = useMemo(
    () => ({
      authLoading,
      currentUser,
      isAuthenticated: Boolean(token && currentUser),
      loadCurrentUser,
      login,
      logout,
      register,
      token,
    }),
    [authLoading, currentUser, loadCurrentUser, login, logout, register, token],
  )

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

export function useAuth() {
  return useContext(AuthContext)
}

