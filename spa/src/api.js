import { getIdToken } from './auth/authService'

const BASE = '/api'

async function request(path, options = {}) {
  const token = await getIdToken()
  const headers = { 'Content-Type': 'application/json' }
  if (token) headers['Authorization'] = `Bearer ${token}`

  const res = await fetch(`${BASE}${path}`, { headers, ...options })
  if (!res.ok) throw new Error(`${res.status} ${res.statusText}`)
  if (res.status === 204) return null
  return res.json()
}

function buildQuery(params) {
  const q = new URLSearchParams()
  Object.entries(params).forEach(([k, v]) => {
    if (v !== undefined && v !== null && v !== '') q.set(k, v)
  })
  const str = q.toString()
  return str ? `?${str}` : ''
}

export const goodsApi = {
  getAll: (params = {}) => request(`/production/goods${buildQuery(params)}`),
  getById: (id) => request(`/production/goods/${id}`),
  create: (goods) => request('/production/goods', { method: 'POST', body: JSON.stringify(goods) }),
  update: (id, goods) => request(`/production/goods/${id}`, { method: 'PUT', body: JSON.stringify(goods) }),
  delete: (id) => request(`/production/goods/${id}`, { method: 'DELETE' }),
  sell: (id, amount) => request(`/production/goods/${id}/sell/${amount}`, { method: 'PUT' }),
}

export const marketplaceApi = {
  getAll: (params = {}) => request(`/marketplace/market${buildQuery(params)}`),
  getByType: (type) => request(`/marketplace/market/${type}`),
}

export const orderApi = {
  getAll: (params = {}) => request(`/order/orders${buildQuery(params)}`),
  getById: (id) => request(`/order/orders/${id}`),
  create: (order) => request('/order/orders', { method: 'POST', body: JSON.stringify(order) }),
  updateStatus: (id, status) => request(`/order/orders/${id}/status?status=${status}`, { method: 'PATCH' }),
}
