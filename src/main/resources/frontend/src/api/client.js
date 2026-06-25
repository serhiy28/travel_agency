import axios from 'axios'

export const api = axios.create({
  baseURL: '/api',
})

api.interceptors.request.use((config) => {
  const token = localStorage.getItem('accessToken')

  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }

  return config
})

export function unwrap(response) {
  return response.data?.results ?? response.data
}

export function getErrorMessage(error) {
  const data = error.response?.data

  if (!data) {
    return 'Сервер недоступний. Перевір, чи Spring Boot запущений на 8080.'
  }

  if (typeof data.message === 'string') {
    return data.message
  }

  if (data.message && typeof data.message === 'object') {
    return Object.values(data.message).join(' ')
  }

  return data.statusMessage || data.error || 'Запит не виконано'
}
