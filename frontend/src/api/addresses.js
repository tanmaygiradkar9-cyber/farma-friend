import { api } from './client'

export const fetchAddresses = () => api.get('/api/addresses').then((r) => r.data)
export const createAddress = (payload) => api.post('/api/addresses', payload).then((r) => r.data)
export const updateAddress = (id, payload) => api.put(`/api/addresses/${id}`, payload).then((r) => r.data)
export const makeDefaultAddress = (id) => api.put(`/api/addresses/${id}/default`).then((r) => r.data)
export const deleteAddress = (id) => api.delete(`/api/addresses/${id}`)