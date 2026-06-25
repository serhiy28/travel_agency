import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { getErrorMessage } from '../api/client'
import { useAuth } from '../contexts/AuthContext'
import { AuthCard } from '../components/AuthCard'
import { TextField } from '../components/TextField'
import { Feedback } from '../components/Feedback'

export function RegisterPage() {
  const navigate = useNavigate()
  const { register } = useAuth()
  const [form, setForm] = useState({
    username: '',
    password: '',
    phoneNumber: '',
  })
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)

  const submit = async (event) => {
    event.preventDefault()
    setLoading(true)
    setError('')

    try {
      await register({
        username: form.username,
        password: form.password,
        phoneNumber: form.phoneNumber,
      })
      navigate('/login')
    } catch (err) {
      setError(getErrorMessage(err))
    } finally {
      setLoading(false)
    }
  }

  return (
    <AuthCard title="Реєстрація">
      <form className="form-stack" onSubmit={submit}>
        <TextField
          label="Логін"
          value={form.username}
          onChange={(value) => setForm({ ...form, username: value })}
          required
        />
        <TextField
          label="Телефон"
          value={form.phoneNumber}
          onChange={(value) => setForm({ ...form, phoneNumber: value })}
        />
        <TextField
          label="Пароль"
          type="password"
          value={form.password}
          onChange={(value) => setForm({ ...form, password: value })}
          minLength="6"
          required
        />
        <Feedback error={error} />
        <button className="primary-button wide-button" type="submit" disabled={loading}>
          {loading ? 'Створення...' : 'Створити акаунт'}
        </button>
      </form>
    </AuthCard>
  )
}

