import { useCallback, useState } from 'react'
import { api, getErrorMessage, unwrap } from '../client'

export function useUsers() {
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')

  const getAll = useCallback(async () => {
    setLoading(true)
    setError('')
    try {
      return await api.get('/users').then(unwrap)
    } catch (err) {
      setError(getErrorMessage(err))
      throw err
    } finally {
      setLoading(false)
    }
  }, [])

  const getById = useCallback(async (id) => {
    setLoading(true)
    setError('')
    try {
      return await api.get(`/users/${id}`).then(unwrap)
    } catch (err) {
      setError(getErrorMessage(err))
      throw err
    } finally {
      setLoading(false)
    }
  }, [])

  const getByUsername = useCallback(async (username) => {
    setLoading(true)
    setError('')
    try {
      return await api.get(`/users/username/${username}`).then(unwrap)
    } catch (err) {
      setError(getErrorMessage(err))
      throw err
    } finally {
      setLoading(false)
    }
  }, [])

  const update = useCallback(async (username, user) => {
    setLoading(true)
    setError('')
    try {
      return await api.put(`/users/update/${username}`, user).then(unwrap)
    } catch (err) {
      setError(getErrorMessage(err))
      throw err
    } finally {
      setLoading(false)
    }
  }, [])

  const changeStatus = useCallback(async (user) => {
    setLoading(true)
    setError('')
    try {
      return await api.patch('/users/changeStatus', user).then(unwrap)
    } catch (err) {
      setError(getErrorMessage(err))
      throw err
    } finally {
      setLoading(false)
    }
  }, [])

  const changeRole = useCallback(async (id, role) => {
    setLoading(true)
    setError('')
    try {
      return await api.patch(`/users/${id}/role`, { role }).then(unwrap)
    } catch (err) {
      setError(getErrorMessage(err))
      throw err
    } finally {
      setLoading(false)
    }
  }, [])

  const getCurrentUser = useCallback(async () => {
    setLoading(true)
    setError('')
    try {
      return await api.get('/users/me').then(unwrap)
    } catch (err) {
      setError(getErrorMessage(err))
      throw err
    } finally {
      setLoading(false)
    }
  }, [])

  const topUpBalance = useCallback(async (amount) => {
    setLoading(true)
    setError('')
    try {
      return await api.post('/users/me/balance', { amount }).then(unwrap)
    } catch (err) {
      setError(getErrorMessage(err))
      throw err
    } finally {
      setLoading(false)
    }
  }, [])

  return {
    loading,
    error,
    getAll,
    getCurrentUser,
    getById,
    getByUsername,
    update,
    changeStatus,
    changeRole,
    topUpBalance,
  }
}

