import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from './router'

const http = axios.create({ baseURL: '/' })

http.interceptors.request.use((config) => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = 'Bearer ' + token
  }
  return config
})

http.interceptors.response.use((response) => {
  const body = response.data
  if (!body || body.code !== '10000') {
    const message = body && body.message ? body.message : '请求失败'
    if (body && (body.code === '20002' || body.code === '20003' || body.code === '20004')) {
      localStorage.removeItem('token')
      localStorage.removeItem('user')
      router.push('/login')
    }
    ElMessage.error(message)
    return Promise.reject(new Error(message))
  }
  return body.data
}, (error) => {
  ElMessage.error('网络异常')
  return Promise.reject(error)
})

export default http
