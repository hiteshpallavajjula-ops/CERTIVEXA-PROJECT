import client from './client'

export const authApi = {
  login: (payload) => client.post('/certivexa/users/login', payload),
  register: (payload) => client.post('/certivexa/users/register', payload),
  profile: (id) => client.get(`/certivexa/users/display/${id}`),
  updateProfile: (id, payload) => client.put(`/certivexa/users/update/${id}`, payload),
  listAll: () => client.get('/certivexa/users/displayall')
}

export const applicationApi = {
  listByUser: (id) => client.get(`/certivexa/application/userapplications/${id}`),
  listAll: () => client.get('/certivexa/application/allapplications'),
  get: (id) => client.get(`/certivexa/application/application/${id}`),
  create: (payload) => client.post('/certivexa/application/create', payload),
  updateStatus: (id, payload) => client.put(`/certivexa/application/update-status/${id}`, payload)
}

export const certificateApi = {
  listByUser: (id) => client.get(`/certivexa/certification/usercertificates/${id}`),
  listAll: () => client.get('/certivexa/certification/allcertificates'),
  get: (id) => client.get(`/certivexa/certification/certificate/${id}`),
  getValidationData: (id) => client.get(`/certivexa/certification/internal/validate/${id}`),
  updateExpiry: (id, expiryDate) => client.put(`/certivexa/certification/admin/${id}/expiry`, { expiryDate }),
  revoke: (id) => client.put(`/certivexa/certification/admin/${id}/revoke`)
}

export const validationApi = {
  verify: (payload) => client.post('/certivexa/validation/verify', payload)
}
