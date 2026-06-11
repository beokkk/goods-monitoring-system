// 文件下载工具函数

/**
 * 下载文件流
 * @param {Blob} blob - 文件blob
 * @param {string} filename - 文件名
 */
export function downloadBlob(blob, filename) {
  const url = window.URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.download = filename
  document.body.appendChild(link)
  link.click()
  document.body.removeChild(link)
  window.URL.revokeObjectURL(url)
}

/**
 * 导出Excel文件
 * @param {Promise} apiPromise - 返回blob的API请求Promise
 * @param {string} filename - 文件名（不含扩展名）
 */
export async function exportExcel(apiPromise, filename = '导出数据') {
  try {
    const blob = await apiPromise
    const fullFilename = `${filename}_${formatDate(new Date(), 'YYYYMMDD_HHmmss')}.xlsx`
    downloadBlob(blob, fullFilename)
    return true
  } catch (error) {
    console.error('导出失败:', error)
    throw error
  }
}

/**
 * 导出CSV文件
 * @param {Array} data - 数据数组
 * @param {Array} columns - 列配置 [{ key: 'name', label: '姓名' }]
 * @param {string} filename - 文件名
 */
export function exportCSV(data, columns, filename = '导出数据') {
  // 表头
  const headers = columns.map(col => col.label).join(',')
  
  // 数据行
  const rows = data.map(row => {
    return columns.map(col => {
      const value = row[col.key]
      // 处理包含逗号或换行符的值
      if (typeof value === 'string' && (value.includes(',') || value.includes('\n'))) {
        return `"${value.replace(/"/g, '""')}"`
      }
      return value !== undefined && value !== null ? value : ''
    }).join(',')
  })
  
  // 合并内容
  const content = [headers, ...rows].join('\n')
  
  // 添加BOM以支持中文
  const blob = new Blob(['\uFEFF' + content], { type: 'text/csv;charset=utf-8' })
  const fullFilename = `${filename}_${formatDate(new Date(), 'YYYYMMDD_HHmmss')}.csv`
  downloadBlob(blob, fullFilename)
}

// 辅助函数
function formatDate(date, format) {
  const d = new Date(date)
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
