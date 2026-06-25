export function PageState({ title, message }) {
  return (
    <section className="page-state">
      <h1>{title}</h1>
      {message && <p>{message}</p>}
    </section>
  )
}

