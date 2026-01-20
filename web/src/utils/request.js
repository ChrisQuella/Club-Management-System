import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '../router'

const request = axios.create({
  baseURL: '/association',
  timeout: 30000
})

// 请求拦截器
request.interceptors.request.use(
  config => {
    const token = localStorage.getItem('token')
    if (token) {
      // 添加token到请求参数
      if (config.method === 'get') {
        config.params = { ...config.params, token }
      } else {
        if (config.data instanceof FormData) {
          config.data.append('token', token)
        } else {
          config.data = { ...config.data, token }
        }
      }
    }
    return config
  },
  error => Promise.reject(error)
)

// 响应拦截器
request.interceptors.response.use(
  response => {
    const res = response.data
    if (res.code === 0) {
      return res
    } else if (res.code === 1) {
      ElMessage.warning(res.msg || '操作失败')
      return Promise.reject(res)
    } else if (res.code === 2) {
      ElMessage.error(res.msg || '操作失败')
      return Promise.reject(res)
    } else {
      return res
    }
  },
  error => {
    ElMessage.error('网络错误，请稍后重试')
    return Promise.reject(error)
  }
)

export default request
