import { api } from './client'

export const fetchDashboard = () => api.get('/api/dashboard/farmer').then((r) => r.data)
export const fetchMyProducts = () => api.get('/api/products/mine').then((r) => r.data)
export const createProduct = (payload) => api.post('/api/products', payload).then((r) => r.data)
export const updateProduct = (id, payload) => api.put(`/api/products/${id}`, payload).then((r) => r.data)
export const deleteProduct = (id) => api.delete(`/api/products/${id}`)

// The browser sets the multipart header itself, so none is written here
export const uploadImage = (id, file) => {
  const body = new FormData()
  body.append('file', file)
  return api.put(`/api/products/${id}/image`, body).then((r) => r.data)
}
export const removeImage = (id) => api.delete(`/api/products/${id}/image`).then((r) => r.data)

// null means "no stock has been set yet" (the backend answers 404 for that)
export const getStock = (id) =>
  api
    .get(`/api/inventory/product/${id}`, { validateStatus: (s) => s === 200 || s === 404 })
    .then((r) => (r.status === 404 ? null : r.data))
export const createStock = (productId, quantityKg) =>
  api.post('/api/inventory', { productId, quantityKg }).then((r) => r.data)
export const addStock = (productId, quantityKg) =>
  api.put(`/api/inventory/product/${productId}/add`, { quantityKg }).then((r) => r.data)

export const fetchInsight = (id) => api.get(`/api/products/${id}/price-insight`).then((r) => r.data)

export const fetchFarmerOrders = () => api.get('/api/orders/farmer').then((r) => r.data)

export const updateOrderStatus = (id, status) =>
  api.put(`/api/orders/${id}/status`, { status }).then((r) => r.data)

export const fetchProductBookings = (productId) =>
  api.get(`/api/prebookings/product/${productId}`).then((r) => r.data)

export const convertBooking = (id) => api.put(`/api/prebookings/${id}/convert`).then((r) => r.data)

export const harvestFailed = (productId) =>
  api.put(`/api/prebookings/product/${productId}/harvest-failed`).then((r) => r.data)