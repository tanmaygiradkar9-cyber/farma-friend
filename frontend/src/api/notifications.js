import { api } from './client'

export const fetchNotifications = (page = 0, size = 15) =>
  api.get('/api/notifications', { params: { page, size } }).then((r) => r.data)

export const fetchUnreadCount = () => api.get('/api/notifications/unread-count').then((r) => r.data.count)

export const markSeen = (id) => api.put(`/api/notifications/${id}/seen`)

export const markAllSeen = () => api.put('/api/notifications/seen-all').then((r) => r.data)