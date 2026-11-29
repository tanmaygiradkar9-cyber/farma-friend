import { api } from './client'

// Empty filters are dropped, because the backend rejects things like category=""
const clean = (params) =>
  Object.fromEntries(Object.entries(params).filter(([, v]) => v !== '' && v != null))

export const fetchProducts = (params) =>
  api.get('/api/products', { params: clean(params) }).then((r) => r.data)

export const fetchProduct = (id) => api.get(`/api/products/${id}`).then((r) => r.data)

// Needs a login; 404 when the farmer has not set the stock yet
export const fetchStock = (id) => api.get(`/api/inventory/product/${id}`).then((r) => r.data)

export const imageSrc = (imageUrl) =>
  imageUrl ? `${import.meta.env.VITE_API_URL}${imageUrl}` : null