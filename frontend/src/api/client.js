import axios from 'axios'

const client = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL,
  headers: { 'Content-Type': 'application/json' }
})

client.interceptors.request.use((config) => {
  const session = localStorage.getItem('certivexa_session')
  if (session) {
    const { token } = JSON.parse(session)
    if (token) config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

export function apiError(error) {
  return error.response?.data?.message || error.response?.data?.error || error.message || 'The request could not be completed.'
}

export default client
