// 表单验证规则

/**
 * 必填验证
 * @param {string} message - 错误消息
 * @returns {Object}
 */
export function required(message = '此项为必填项') {
  return { required: true, message, trigger: 'blur' }
}

/**
 * 邮箱验证
 * @param {string} message - 错误消息
 * @returns {Object}
 */
export function email(message = '请输入正确的邮箱地址') {
  return {
    type: 'email',
    message,
    trigger: 'blur'
  }
}

/**
 * 手机号验证
 * @param {string} message - 错误消息
 * @returns {Object}
 */
export function mobile(message = '请输入正确的手机号') {
  return {
    pattern: /^1[3-9]\d{9}$/,
    message,
    trigger: 'blur'
  }
}

/**
 * 长度范围验证
 * @param {number} min - 最小长度
 * @param {number} max - 最大长度
 * @param {string} message - 错误消息
 * @returns {Object}
 */
export function lengthRange(min, max, message) {
  return {
    min,
    max,
    message: message || `长度应在 ${min} 到 ${max} 个字符之间`,
    trigger: 'blur'
  }
}

/**
 * 数值范围验证
 * @param {number} min - 最小值
 * @param {number} max - 最大值
 * @param {string} message - 错误消息
 * @returns {Object}
 */
export function numberRange(min, max, message) {
  return {
    validator: (rule, value, callback) => {
      if (value === undefined || value === null || value === '') {
        callback()
        return
      }
      const num = Number(value)
      if (isNaN(num)) {
        callback(new Error('请输入数字'))
      } else if (num < min || num > max) {
        callback(new Error(message || `数值应在 ${min} 到 ${max} 之间`))
      } else {
        callback()
      }
    },
    trigger: 'blur'
  }
}

/**
 * 正整数验证
 * @param {string} message - 错误消息
 * @returns {Object}
 */
export function positiveInteger(message = '请输入正整数') {
  return {
    pattern: /^[1-9]\d*$/,
    message,
    trigger: 'blur'
  }
}

/**
 * 密码强度验证
 * @param {number} minLength - 最小长度
 * @returns {Object}
 */
export function password(minLength = 6) {
  return {
    validator: (rule, value, callback) => {
      if (!value || value.length < minLength) {
        callback(new Error(`密码长度至少为 ${minLength} 位`))
        return
      }
      // 检查是否包含字母和数字
      const hasLetter = /[a-zA-Z]/.test(value)
      const hasNumber = /\d/.test(value)
      if (!hasLetter || !hasNumber) {
        callback(new Error('密码必须包含字母和数字'))
        return
      }
      callback()
    },
    trigger: 'blur'
  }
}

/**
 * 确认密码验证
 * @param {Function} getPassword - 获取密码的函数
 * @param {string} message - 错误消息
 * @returns {Object}
 */
export function confirmPassword(getPassword, message = '两次输入的密码不一致') {
  return {
    validator: (rule, value, callback) => {
      if (!value || value.trim() === '') {
        callback(new Error('请确认密码'))
        return
      }
      if (value !== getPassword()) {
        callback(new Error(message))
      } else {
        callback()
      }
    },
    trigger: 'blur'
  }
}


/**
 * 日期范围验证
 * @param {string} startField - 开始日期字段名
 * @param {string} message - 错误消息
 * @returns {Object}
 */
export function dateRange(startField, message = '结束日期不能早于开始日期') {
  return {
    validator: (rule, value, callback, source) => {
      const startDate = source[startField]
      if (startDate && value && new Date(value) < new Date(startDate)) {
        callback(new Error(message))
      } else {
        callback()
      }
    },
    trigger: 'change'
  }
}

// 预定义的表单验证规则集合
export const formRules = {
  // 登录表单
  login: {
    username: [required('请输入用户名'), lengthRange(3, 20)],
    password: [required('请输入密码'), lengthRange(6, 20)]
  },
  
  // 注册表单
  register: {
    username: [required('请输入用户名'), lengthRange(3, 20)],
    password: [required('请输入密码'), password()],
    confirmPassword: [required('请确认密码')],
    email: [email()],
    nickname: [lengthRange(2, 20, '昵称长度应在 2 到 20 个字符之间')]
  },
  
  // 物品表单
  item: {
    name: [required('请输入物品名称'), lengthRange(1, 100)],
    categoryId: [required('请选择分类')],
    locationId: [required('请选择存放位置')],
    quantity: [required('请输入数量'), positiveInteger('数量必须是正整数')],
    unit: [required('请输入单位'), lengthRange(1, 20)],
    expiryDate: []
  },
  
  // 分类/位置表单
  category: {
    name: [required('请输入名称'), lengthRange(1, 50)]
  },
  
  // 用户资料表单
  profile: {
    nickname: [lengthRange(2, 20)],
    email: [email()],
    mobile: [mobile()]
  },
  
  // 修改密码表单
  changePassword: {
    oldPassword: [required('请输入原密码')],
    newPassword: [required('请输入新密码'), password()],
    confirmPassword: [required('请确认新密码')]
  }
}

export default formRules
