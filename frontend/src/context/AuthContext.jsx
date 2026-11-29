import { createContext, useCallback, useContext, useEffect, useState } from 'react'
import { useQueryClient } from '@tanstack/react-query'
import { tokenStore } from '../api/client'
import * as authApi from '../api/auth'

const AuthContext = createContext(null)

export function AuthProvider({ children }) {
  const queryClient = useQueryClient()
  const [user, setUser] = useState(null)
  // True while a saved token is being checked on the first load
  const [loading, setLoading] = useState(Boolean(tokenStore.get()))

  useEffect(() => {
    if (!tokenStore.get()) return
    authApi
      .me()
      .then(setUser)
      .catch(() => tokenStore.clear())
      .finally(() => setLoading(false))
  }, [])

  // The API client fires this event when the backend says the token is no longer valid
  useEffect(() => {
    const onExpired = () => {
      queryClient.clear()
      setUser(null)
    }
    window.addEventListener('auth:expired', onExpired)
    return () => window.removeEventListener('auth:expired', onExpired)
  }, [queryClient])

  const login = useCallback(
    async (email, password) => {
      const data = await authApi.login(email, password)
      // Anything cached for the previous user must not leak into this session
      queryClient.clear()
      tokenStore.set(data.token)
      setUser(data.user)
      return data.user
    },
    [queryClient],
  )

  const logout = useCallback(() => {
    tokenStore.clear()
    queryClient.clear()
    setUser(null)
  }, [queryClient])

  // Used after a password change, which returns a new token
  const applySession = useCallback((token, nextUser) => {
    tokenStore.set(token)
    setUser(nextUser)
  }, [])

  const updateUser = useCallback((nextUser) => setUser(nextUser), [])

  return (
    <AuthContext.Provider value={{ user, loading, login, logout, applySession, updateUser }}>
      {children}
    </AuthContext.Provider>
  )
}

export const useAuth = () => useContext(AuthContext)