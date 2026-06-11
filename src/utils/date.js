// 日期工具函数

/**
 * 格式化日期
 * @param {string|Date} date - 日期
 * @param {string} format - 格式模板
 * @returns {string}
 */
export function formatDate(date, format = 'YYYY-MM-DD') {
  if (!date) return '-'
  
  const d = new Date(date)
  if (isNaN(d.getTime())) return '-'
  
  const year = d.getFullYear()
  const month = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  const hours = String(d.getHours()).padStart(2, '0')
  const minutes = String(d.getMinutes()).padStart(2, '0')
  const seconds = String(d.getSeconds()).padStart(2, '0')
  
  return format
    .replace('YYYY', year)
    .replace('MM', month)
    .replace('DD', day)
    .replace('HH', hours)
    .replace('mm', minutes)
    .replace('ss', seconds)
}

/**
 * 计算剩余天数
 * @param {string|Date} expiryDate - 过期日期
 * @returns {number} - 剩余天数（负数表示已过期）
 */
export function getRemainingDays(expiryDate) {
  if (!expiryDate) return null
  
  const expiry = new Date(expiryDate)
  const today = new Date()
  
  // 重置时间为当天零点
  today.setHours(0, 0, 0, 0)
  expiry.setHours(0, 0, 0, 0)
  
  const diffTime = expiry - today
  const diffDays = Math.ceil(diffTime / (1000 * 60 * 60 * 24))
  
  return diffDays
}

/**
 * 获取效期状态
 * @param {string|Date} expiryDate - 过期日期
 * @param {number} warningDays - 警告天数阈值
 * @returns {Object} - { status: 'normal'|'warning'|'expired', text: string, days: number }
 */
export function getExpiryStatus(expiryDate, warningDays = 30) {
  const days = getRemainingDays(expiryDate)
  
  if (days === null) {
    return { status: 'none', text: '无过期时间', days: null }
  }
  
  if (days < 0) {
    return { status: 'expired', text: `已过期 ${Math.abs(days)} 天`, days }
  }
  
  if (days <= warningDays) {
    return { status: 'warning', text: `剩余 ${days} 天`, days }
  }
  
  return { status: 'normal', text: `剩余 ${days} 天`, days }
}

/**
 * 获取效期状态对应的类型（用于Element Plus Tag）
 * @param {string} status - 状态
 * @returns {string}
 */
export function getExpiryType(status) {
  const typeMap = {
    'normal': 'success',
    'warning': 'warning',
    'expired': 'danger',
    'none': 'info'
  }
  return typeMap[status] || 'info'
}

/**
 * 格式化相对时间
 * @param {string|Date} date - 日期
 * @returns {string}
 */
export function formatRelativeTime(date) {
  if (!date) return '-'
  
  const d = new Date(date)
  const now = new Date()
  const diff = now - d
  
  const minute = 60 * 1000
  const hour = 60 * minute
  const day = 24 * hour
  const week = 7 * day
  
  if (diff < minute) {
    return '刚刚'
  } else if (diff < hour) {
    return `${Math.floor(diff / minute)} 分钟前`
  } else if (diff < day) {
    return `${Math.floor(diff / hour)} 小时前`
  } else if (diff < week) {
    return `${Math.floor(diff / day)} 天前`
  } else {
    return formatDate(date)
  }
}
