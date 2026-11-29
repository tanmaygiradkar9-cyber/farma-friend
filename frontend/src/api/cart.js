import { api } from './client'

export const fetchCart = () => api.get('/api/cart').then((r) => r.data)

export const addToCart = (productId, quantityKg) =>
  api.post('/api/cart/items', { productId, quantityKg }).then((r) => r.data)

export const updateCartItem = (productId, quantityKg) =>
  api.put(`/api/cart/items/${productId}`, { quantityKg }).then((r) => r.data)

export const removeCartItem = (productId) =>
  api.delete(`/api/cart/items/${productId}`).then((r) => r.data)