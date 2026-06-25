export function AuthCard({ title, children }) {
  return (
    <section className="auth-layout">
      <div className="auth-card">
        <p className="eyebrow">JWT API</p>
        <h1>{title}</h1>
        {children}
      </div>
    </section>
  )
}

