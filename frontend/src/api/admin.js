import { api } from './client'

export const addMandiPrice = (payload) => api.post('/api/mandi-prices', payload).then((r) => r.data)

export const fetchMandiPrices = (crop) =>
  api.get('/api/mandi-prices', { params: { crop } }).then((r) => r.data)

// job is "convert-prebookings" or "expire-products"; asOf is optional (YYYY-MM-DD)
export const runJob = (job, asOf) =>
  api.post(`/api/admin/jobs/${job}`, null, { params: asOf ? { asOf } : {} }).then((r) => r.data)