import axios from 'axios'
import { ElMessage } from 'element-plus'

const service = axios.create({
    // Bypass Vite Proxy to rule out proxy timeouts
    baseURL: 'http://localhost:8080/api',
    timeout: 300000 // 5 minutes for slow local AI
})

// Request interceptor
service.interceptors.request.use(
    config => {
        // Add token if needed
        console.log('[Debug] Request URL:', config.url, 'Timeout:', config.timeout)
        return config
    },
    error => {
        return Promise.reject(error)
    }
)

// Response interceptor
service.interceptors.response.use(
    response => {
        const res = response.data
        // Custom Code Check
        if (res.code !== 200) {
            ElMessage.error(res.msg || 'Error')
            return Promise.reject(new Error(res.msg || 'Error'))
        } else {
            return res
        }
    },
    error => {
        ElMessage.error(error.message)
        return Promise.reject(error)
    }
)

export default service
