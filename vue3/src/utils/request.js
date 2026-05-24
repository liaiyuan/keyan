import axios from 'axios'
import { ElMessage } from 'element-plus'
import { useUserStore } from '../stores/user'

// 创建axios实例
const service = axios.create({
  baseURL: 'http://localhost:8081', // 基础URL
  timeout: 10000 // 请求超时时间
})

// 不需要token的白名单路径
const whiteList = ['/api/user/login', '/api/user/register']

// 请求拦截器
service.interceptors.request.use(
  config => {
    // 判断是否需要添加token
    const isWhite = whiteList.some(path => config.url.includes(path))
    
    if (!isWhite) {
      const userStore = useUserStore()
      const token = userStore.token || localStorage.getItem('token')
      
      if (token) {
        // 在请求头中添加token
        config.headers['Authorization'] = token
      }
    }
    
    return config
  },
  error => {
    console.error('请求错误:', error)
    return Promise.reject(error)
  }
)

// 响应拦截器
service.interceptors.response.use(
  response => {
    const res = response.data
    
    // 根据后端返回的状态码进行处理
    if (res.code !== 200) {
      ElMessage.error(res.message || '请求失败')
      
      // 401: 未登录或token过期
      if (res.code === 401) {
        // 清除用户信息并跳转到登录页
        const userStore = useUserStore()
        userStore.logout()
        window.location.href = '/login'
      }
      
      return Promise.reject(new Error(res.message || '请求失败'))
    } else {
      return res
    }
  },
  error => {
    console.error('响应错误:', error)
    ElMessage.error(error.message || '网络错误')
    return Promise.reject(error)
  }
)

export default service