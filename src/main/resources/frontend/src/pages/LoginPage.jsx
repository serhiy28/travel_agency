import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { getErrorMessage } from '../api/client'
import { useAuth } from '../contexts/AuthContext'
import { AuthCard } from '../components/AuthCard'
import { TextField } from '../components/TextField'
import { Feedback } from '../components/Feedback'

export function LoginPage() {
  const navigate = useNavigate()
  const { login } = useAuth()
  const [form, setForm] = useState({ username: '', password: '' })
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)

  const submit = async (event) => {
    event.preventDefault()
    setLoading(true)
    setError('')

    try {
      await login(form)
      navigate('/dashboard')
    } catch (err) {
      setError(getErrorMessage(err))
    } finally {
      setLoading(false)
    }
  }

  return (
    <AuthCard title="Вхід">
      <form className="form-stack" onSubmit={submit}>
        <TextField
          label="Логін"
          value={form.username}
          onChange={(value) => setForm({ ...form, username: value })}
          required
        />
        <TextField
          label="Пароль"
          type="password"
          value={form.password}
          onChange={(value) => setForm({ ...form, password: value })}
          required
        />
        <Feedback error={error} />
        <button className="primary-button wide-button" type="submit" disabled={loading}>
          {loading ? 'Вхід...' : 'Увійти'}
        </button>
        <p className="form-note">
          Немає акаунта? <Link to="/register">Створи профіль</Link>
        </p>
      </form>
    </AuthCard>
  )
}

