import request from './request'

export const messageApi = {
  send(data) {
    return request.post('/message', data)
  },

  getMyMessages(params) {
    return request.get('/message/my', { params })
  },

  getConversation(otherUserId, params) {
    return request.get(`/message/conversation/${otherUserId}`, { params })
  },

  markAsRead(id) {
    return request.put(`/message/${id}/read`)
  },

  markAllAsRead() {
    return request.put('/message/read-all')
  },

  getUnreadCount() {
    return request.get('/message/unread-count')
  },

  recallMessage(id) {
    return request.delete(`/message/${id}/recall`)
  },

  clearChatHistory(otherUserId) {
    return request.delete(`/message/clear/${otherUserId}`)
  }
}

export default messageApi
