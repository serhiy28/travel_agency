export function Feedback({ message, error }) {
  if (!message && !error) {
    return null
  }

  return (
    <div className={error ? 'feedback feedback-error' : 'feedback feedback-success'}>
      {error || message}
    </div>
  )
}

