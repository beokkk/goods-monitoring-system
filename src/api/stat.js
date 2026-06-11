import request from './request'

export const statApi = {
  getDashboard() {
    return request.get('/stat/dashboard')
  },

  getCategoryDistribution() {
    return request.get('/stat/category-distribution')
  },

  getLocationDistribution() {
    return request.get('/stat/location-distribution')
  },

  getExpiryTrend() {
    return request.get('/stat/expiry-trend')
  },

  getCategoryStats() {
    return Promise.resolve([])
  },

  getLocationStats() {
    return Promise.resolve([])
  },

  getExpiryStats() {
    return Promise.resolve([])
  },

  getConsumptionTrend(params) {
    return Promise.resolve([])
  },

  exportItems(params) {
    return Promise.reject(new Error('功能未实现'))
  },

  exportStats(type) {
    return Promise.reject(new Error('功能未实现'))
  }
}

export default statApi
