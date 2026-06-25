import { useCallback, useState } from 'react'
import { api, getErrorMessage, unwrap } from '../client'

export function useMeta() {
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')

  const getVoucherOptions = useCallback(async () => {
    setLoading(true)
    setError('')
    try {
      return await api.get('/meta/voucher-options').then(unwrap)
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
    getVoucherOptions,
  }
}

