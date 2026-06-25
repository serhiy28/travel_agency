import { useState, useEffect } from 'react'

export function Alert({ type = 'error', title, message, onClose, autoClose = 5000 }) {
  const [isVisible, setIsVisible] = useState(true)

  useEffect(() => {
    if (!autoClose) return

    const timer = setTimeout(() => {
      handleClose()
    }, autoClose)

    return () => clearTimeout(timer)
  }, [autoClose])

  const handleClose = () => {
    setIsVisible(false)
    onClose?.()
  }

  if (!isVisible) return null

  const bgColor = type === 'error' ? 'var(--danger-soft)' : 'var(--success-soft)'
  const textColor = type === 'error' ? 'var(--danger)' : 'var(--success)'
  const icon = type === 'error' ? '⚠️' : '✓'

  return (
    <>
      <div className="alert-overlay" onClick={handleClose} />
      <div className={`alert alert-${type}`} style={{
        background: bgColor,
        color: textColor,
      }}>
        <div className="alert-header">
          <span className="alert-icon">{icon}</span>
          {title && <h3 className="alert-title">{title}</h3>}
        </div>
        {message && <p className="alert-message">{message}</p>}
        <button
          className="alert-close"
          type="button"
          onClick={handleClose}
          aria-label="Close alert"
        >
          ✕
        </button>
      </div>
    </>
  )
}

