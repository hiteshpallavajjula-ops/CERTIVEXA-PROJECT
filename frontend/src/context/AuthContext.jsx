import { createContext, useContext, useMemo, useState } from 'react'
import { authApi } from '../api/services'

const AuthContext = createContext(null)
const key = 'certivexa_session'

function readSession() {
  try {
    return JSON.parse(localStorage.getItem(key)) || null
  } catch {
    localStorage.removeItem(key)
    return null
  }
}

export function AuthProvider({ children }) {
  const [session, setSession] = useState(readSession)

  async function login(email, password) {
    const { data } = await authApi.login({ email, password })
    const next = { ...data, token: data.token || null }
    localStorage.setItem(key, JSON.stringify(next))
    setSession(next)
    return next
  }

  async function register(payload) {
    return authApi.register(payload)
  }

  function logout() {
    localStorage.removeItem(key)
    setSession(null)
  }

  const value = useMemo(() => ({
    session,
    user: session,
    login,
    register,
    logout,
    isAuthenticated: Boolean(session),
    isAdmin: session?.role === 'ADMIN'
  }), [session])

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

export function useAuth() {
  const value = useContext(AuthContext)
  if (!value) throw new Error('useAuth must be used inside AuthProvider')
  return value
}
