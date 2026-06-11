import request from './request'

export default {
  // 获取列表
  getList(params) {
    return request({
      url: '/items',
      method: 'get',
      params
    })
  },

  // 获取详情
  getDetail(id) {
    return request({
      url: `/items/${id}`,
      method: 'get'
    })
  },

  // 新增
  addItem(data) {
    return request({
      url: '/items',
      method: 'post',
      data
    })
  },

  // 更新
  updateItem(data) {
    return request({
      url: `/items/${data.id}`,
      method: 'put',
      data
    })
  },

  // 删除
  deleteItem(id) {
    return request({
      url: `/items/${id}`,
      method: 'delete'
    })
  },

  // 获取分类
  getCategories() {
    return request({
      url: '/categories',
      method: 'get'
    })
  },

  // 获取位置
  getLocations() {
    return request({
      url: '/locations',
      method: 'get'
    })
  },

  // 获取即将过期物品
  getExpiringItems() {
    return request({
      url: '/items/expiring',
      method: 'get'
    })
  },

  // 获取已过期物品
  getExpiredItems() {
    return request({
      url: '/items/expired',
      method: 'get'
    })
  },

  // 消耗物品
  consumeItem(data) {
    return request({
      url: `/items/${data.itemId}/consume`,
      method: 'post',
      data: { quantity: data.quantity }
    })
  }
}
