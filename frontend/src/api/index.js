import axios from 'axios'

const api = axios.create({
  baseURL: '/api',
  timeout: 10000
})

export const orderApi = {
  create: (data) => api.post('/orders', data),
  getAll: () => api.get('/orders'),
  getById: (id) => api.get(`/orders/${id}`),
  getByNo: (orderNo) => api.get(`/orders/no/${orderNo}`),
  pickup: (id, courierId) => api.post(`/orders/${id}/pickup`, { courierId }),
  sign: (id) => api.post(`/orders/${id}/sign`),
  deliveryFailed: (id, reason, action) => api.post(`/orders/${id}/delivery-failed`, { reason, action }),
  redirect: (id) => api.post(`/orders/${id}/redirect`),
  cancel: (id) => api.post(`/orders/${id}/cancel`),
  processPending: () => api.post('/orders/process-pending')
}

export const feeApi = {
  calculate: (data) => api.post('/fee/calculate', data)
}

export const siteApi = {
  getAll: () => api.get('/sites'),
  getById: (id) => api.get(`/sites/${id}`),
  getByArea: (area) => api.get(`/sites/area/${area}`),
  create: (data) => api.post('/sites', data),
  update: (id, data) => api.put(`/sites/${id}`, data),
  delete: (id) => api.delete(`/sites/${id}`),
  getHubs: () => api.get('/sites/type/hubs'),
  getSubSites: (hubId) => api.get(`/sites/${hubId}/subsites`)
}

export const courierApi = {
  getAll: () => api.get('/couriers'),
  getById: (id) => api.get(`/couriers/${id}`),
  getBySite: (siteId) => api.get(`/couriers/site/${siteId}`),
  getAvailable: () => api.get('/couriers/available')
}

export const packageApi = {
  getAll: () => api.get('/packages'),
  getById: (id) => api.get(`/packages/${id}`),
  getByNo: (packageNo) => api.get(`/packages/no/${packageNo}`),
  getByOrderId: (orderId) => api.get(`/packages/order/${orderId}`),
  updateStatus: (id, status) => api.put(`/packages/${id}/status`, { status })
}

export const commonApi = {
  getAreas: () => api.get('/common/areas'),
  getSites: () => api.get('/common/sites'),
  getCouriers: () => api.get('/common/couriers')
}

export default api
