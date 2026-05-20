import axios from 'axios'

/**
 * HTTP 请求工具（Mock 模式）
 * 在没有后端的情况下，使用本地 mock 数据模拟 API 响应
 */
const request = axios.create({
  baseURL: '',
  timeout: 10000,
})

// 响应拦截器：提取 data 字段
request.interceptors.response.use(
  (response) => {
    const res = response.data
    if (res.code === 200) {
      return res.data
    }
    return Promise.reject(new Error(res.message || '请求失败'))
  },
  (error) => {
    return Promise.reject(error)
  }
)

export default request
