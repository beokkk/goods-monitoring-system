import request from './request'

export const saleApi = {
  publishSale(data) {
    return request.post('/sale/publish', data)
  },

  updateSale(id, data) {
    return request.put(`/sale/${id}`, data)
  },

  getSaleList(params) {
    return request.get('/sale/list', { params })
  },

  getSaleDetail(id) {
    return request.get(`/sale/${id}`)
  },

  getMySales(params) {
    return request.get('/sale/my-posts', { params })
  },

  getMyPurchases(params) {
    return request.get('/sale/my-purchases', { params })
  },

  getSellerOrders(params) {
    return request.get('/sale/seller/orders', { params })
  },

  markAsSold(id) {
    return request.put(`/sale/${id}/mark-sold`)
  },

  offShelf(id) {
    return request.put(`/sale/${id}/off-shelf`)
  },

  toggleFavorite(id) {
    return request.post(`/sale/${id}/favorite`)
  },

  getMyFavorites(params) {
    return request.get('/sale/my-favorites', { params })
  },

  payOrder(saleId, quantity) {
    return request.post('/sale/pay', null, { params: { saleId, quantity } })
  },

  shipOrder(transactionId) {
    return request.put(`/sale/transaction/${transactionId}/ship`)
  },

  confirmReceipt(transactionId) {
    return request.put(`/sale/transaction/${transactionId}/confirm`)
  },

  cancelTransaction(transactionId) {
    return request.put(`/sale/transaction/${transactionId}/cancel`)
  },

  getSellerHistory(userId, params) {
    return request.get(`/sale/seller/${userId}/history`, { params })
  },

  deleteSale(id) {
    return request.delete(`/sale/${id}`)
  },

  getSellerSales(userId, params) {
    return request.get(`/sale/seller/${userId}`, { params })
  },

  uploadImage(file) {
    const formData = new FormData()
    formData.append('file', file)
    return request.post('/sale/upload-image', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
  },

  deleteImage(fileName) {
    const name = fileName.split('/').pop()
    return request.delete(`/sale/images/${name}`)
  },

  getPendingSales(params) {
    return request.get('/admin/sale/pending', { params })
  },

  auditSale(id, approved, remark) {
    return request.put(`/admin/sale/${id}/audit`, null, { params: { approved, remark } })
  },

  getAllSales(params) {
    return request.get('/admin/sale/all', { params })
  }
}

export default saleApi
