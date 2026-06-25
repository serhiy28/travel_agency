import { useCallback, useState } from 'react'
import { api, getErrorMessage, unwrap } from '../client'

export function useVouchers() {
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')

  const getAll = useCallback(async (filters = {}) => {
    setLoading(true)
    setError('')
    try {
      const params = Object.fromEntries(
        Object.entries(filters).filter(([, value]) => value !== '')
      )
      return await api.get('/vouchers', { params }).then(unwrap)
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
      return await api.get(`/vouchers/${id}`).then(unwrap)
    } catch (err) {
      setError(getErrorMessage(err))
      throw err
    } finally {
      setLoading(false)
    }
  }, [])

  const getByUserId = useCallback(async (userId) => {
    setLoading(true)
    setError('')
    try {
      return await api.get(`/vouchers/user/${userId}`).then(unwrap)
    } catch (err) {
      setError(getErrorMessage(err))
      throw err
    } finally {
      setLoading(false)
    }
  }, [])

  const create = useCallback(async (voucher) => {
    setLoading(true)
    setError('')
    try {
      return await api.post('/vouchers', voucher).then(unwrap)
    } catch (err) {
      setError(getErrorMessage(err))
      throw err
    } finally {
      setLoading(false)
    }
  }, [])

  const update = useCallback(async (id, voucher) => {
    setLoading(true)
    setError('')
    try {
      return await api.patch(`/vouchers/${id}`, voucher).then(unwrap)
    } catch (err) {
      setError(getErrorMessage(err))
      throw err
    } finally {
      setLoading(false)
    }
  }, [])

  const delete_ = useCallback(async (id) => {
    setLoading(true)
    setError('')
    try {
      return await api.delete(`/vouchers/${id}`)
    } catch (err) {
      setError(getErrorMessage(err))
      throw err
    } finally {
      setLoading(false)
    }
  }, [])

  const changeHotStatus = useCallback(async (id, isHot) => {
    setLoading(true)
    setError('')
    try {
      return await api.patch(`/vouchers/${id}/status`, { isHot }).then(unwrap)
    } catch (err) {
      setError(getErrorMessage(err))
      throw err
    } finally {
      setLoading(false)
    }
  }, [])

  const changeStatus = useCallback(async (id, status) => {
    setLoading(true)
    setError('')
    try {
      return await api.patch(`/vouchers/${id}/voucher-status`, { status }).then(unwrap)
    } catch (err) {
      setError(getErrorMessage(err))
      throw err
    } finally {
      setLoading(false)
    }
  }, [])

  const order = useCallback(async (id) => {
    setLoading(true)
    setError('')
    try {
      return await api.post(`/vouchers/${id}/order`).then(unwrap)
    } catch (err) {
      setError(getErrorMessage(err))
      throw err
    } finally {
      setLoading(false)
    }
  }, [])

  const pay = useCallback(async (id) => {
    setLoading(true)
    setError('')
    try {
      return await api.post(`/vouchers/${id}/pay`).then(unwrap)
    } catch (err) {
      setError(getErrorMessage(err))
      throw err
    } finally {
      setLoading(false)
    }
  }, [])

  const cancel = useCallback(async (id) => {
    setLoading(true)
    setError('')
    try {
      return await api.post(`/vouchers/${id}/cancel`).then(unwrap)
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
    getById,
    getByUserId,
    create,
    update,
    delete: delete_,
    changeHotStatus,
    changeStatus,
    order,
    pay,
    cancel,
  }
}

