import { api } from './client'

export const placeOrder = (addressId) => api.post('/api/orders', { addressId }).then((r) => r.data)
export const fetchMyOrders = () => api.get('/api/orders/my').then((r) => r.data)
export const fetchOrder = (id) => api.get(`/api/orders/${id}`).then((r) => r.data)
export const fetchOrderHistory = (id) => api.get(`/api/orders/${id}/history`).then((r) => r.data)
export const cancelOrder = (id) => api.put(`/api/orders/${id}/cancel`).then((r) => r.data)

export const fetchMyPreBookings = () => api.get('/api/prebookings/my').then((r) => r.data)
export const cancelPreBooking = (id) => api.put(`/api/prebookings/${id}/cancel`).then((r) => r.data)

// 402 (payment failed) is a normal answer here, not an exception
export const payCheckout = (checkoutId, method, simulateFailure) =>
  api
    .post(
      `/api/payments/checkout/${checkoutId}/pay`,
      { method, simulateFailure },
      { validateStatus: (status) => status === 200 || status === 402 },
    )
    .then((r) => r.data)

export const prebook = (payload) => api.post('/api/prebookings', payload).then((r) => r.data)