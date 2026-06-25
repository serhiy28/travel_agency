import { useState } from 'react'

/**
 * Hook for managing component feedback (messages and errors)
 */
export function useFeedback() {
  const [message, setMessage] = useState('')
  const [error, setError] = useState('')

  const showSuccess = (msg) => {
    setMessage(msg)
    setError('')
  }

  const showError = (err) => {
    setError(err)
    setMessage('')
  }

  const clear = () => {
    setMessage('')
    setError('')
  }

  return {
    message,
    error,
    showSuccess,
    showError,
    clear,
  }
}

