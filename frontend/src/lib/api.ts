
import axios from 'axios'
import { session } from './session'

export const api = axios.create({
  baseURL:
    import.meta.env.VITE_API_URL ||
    'http://localhost:8081/api',

  timeout: 15000,

  headers: {
    'Content-Type': 'application/json',
    Accept: 'application/json',
  },
})

api.interceptors.request.use((config) => {
  const token = session.getToken()

  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }

  return config
})

api.interceptors.response.use(
  (response) => response,

  (error) => {
    const status = error.response?.status
    const url = error.config?.url ?? ''

    if (
      status === 401 &&
      url !== '/auth/login' &&
      !(
        url === '/usuarios' &&
        error.config?.method === 'post'
      )
    ) {
      session.clear()

      window.dispatchEvent(
        new Event('devtask:unauthorized'),
      )
    }

    return Promise.reject(error)
  },
)
