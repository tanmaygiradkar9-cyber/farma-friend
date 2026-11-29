import { api } from './client'

export const login = (email, password) =>
  api.post('/api/users/login', { email, password }).then((r) => r.data)

export const register = (payload) => api.post('/api/users/register', payload).then((r) => r.data)

export const me = () => api.get('/api/users/me').then((r) => r.data)

export const updateProfile = (payload) => api.put('/api/users/me', payload).then((r) => r.data)

// The answer carries a fresh token, because older tokens stop working after a password change
export const changePassword = (currentPassword, newPassword) =>
  api.put('/api/users/me/password', { currentPassword, newPassword }).then((r) => r.data)