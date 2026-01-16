import { defineStore } from 'pinia'
import axios from 'axios'

export const useUserStore = defineStore('user', {
    state: () => ({
        token: localStorage.getItem('token') || '',
        userInfo: JSON.parse(localStorage.getItem('userInfo') || '{}')
    }),

    actions: {
        async loginRequest(loginForm) {
            try {
                // Correct endpoint for AuthController
                const response = await axios.post('http://localhost:8080/api/auth/login', loginForm)
                const result = response.data

                if (result.code === 200) {
                    // Mock token since backend doesn't perform full JWT yet
                    this.token = 'mock-token-' + Date.now()
                    this.userInfo = result.data

                    // Persist to local storage
                    localStorage.setItem('token', this.token)
                    localStorage.setItem('userInfo', JSON.stringify(this.userInfo))
                } else {
                    throw new Error(result.msg || '登录失败')
                }
            } catch (error) {
                throw error
            }
        },

        logout() {
            this.token = ''
            this.userInfo = {}
            localStorage.removeItem('token')
            localStorage.removeItem('userInfo')
        }
    }
})
