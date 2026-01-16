<template>
  <div class="login-container">
    <div class="login-content">
      <div class="login-title">
        <h1>智慧校园综合服务平台</h1>

      </div>
      
      <el-card class="login-card">
        <el-tabs v-model="activeRole" stretch class="role-tabs">
          <el-tab-pane name="student" label="学生登录">
            <template #label>
              <span class="custom-tab-label">
                <el-icon><User /></el-icon>
                <span>学生</span>
              </span>
            </template>
          </el-tab-pane>
          <el-tab-pane name="teacher" label="教师登录">
             <template #label>
              <span class="custom-tab-label">
                <el-icon><Reading /></el-icon>
                <span>教师</span>
              </span>
            </template>
          </el-tab-pane>
          <el-tab-pane name="admin" label="管理员">
             <template #label>
              <span class="custom-tab-label">
                <el-icon><Monitor /></el-icon>
                <span>管理</span>
              </span>
            </template>
          </el-tab-pane>
        </el-tabs>

        <el-form :model="form" class="login-form" size="large">
          <el-form-item>
            <el-input v-model="form.username" placeholder="请输入账号" prefix-icon="User" />
          </el-form-item>
          <el-form-item>
            <el-input 
              v-model="form.password" 
              type="password" 
              placeholder="请输入密码" 
              prefix-icon="Lock" 
              show-password
              @keyup.enter="handleLogin" 
            />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :loading="loading" class="login-button" @click="handleLogin">
              立即登录
            </el-button>
          </el-form-item>
        </el-form>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '../stores/user'
import { User, Reading, Monitor, Lock, UserFilled } from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)
const activeRole = ref('student') // 默认学生端

const form = reactive({
  username: '',
  password: ''
})

const handleLogin = async () => {
    if (!form.username || !form.password) {
        ElMessage.warning('请输入账号和密码')
        return
    }

    loading.value = true
    try {
        const loginData = {
            ...form,
            role: activeRole.value
        }
        await userStore.loginRequest(loginData)
        
        const realRole = userStore.userInfo?.roleKey
        
        // 角色校验逻辑
        // Strict check: selected tab must match role (except admin who might test things, but let's be strict for cleanliness)
        if (realRole !== activeRole.value) {
             throw new Error(`当前选择的是[${getRoleName(activeRole.value)}]入口，检测到您是[${getRoleName(realRole)}]账号，请切换标签页登录。`)
        }

        ElMessage.success('登录成功')
        
        // 根据角色跳转
        if (realRole === 'student') {
            router.push('/student')
        } else if (realRole === 'teacher') {
            router.push('/teacher')
        } else {
            router.push('/admin')
        }
    } catch (error) {
        console.error('Login failed:', error)
        ElMessage.error(error.message || '登录失败')
        if (error.message.includes('入口')) {
            userStore.logout()
        }
    } finally {
        loading.value = false
    }
}

const getRoleName = (key) => {
    const map = {
        student: '学生',
        teacher: '教师',
        admin: '管理员'
    }
    return map[key] || key
}
</script>

<style scoped>
.login-container {
  height: 100vh;
  width: 100vw;
  display: flex;
  justify-content: center;
  align-items: center;
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
  /* 或者用背景图 */
  /* background-image: url('https://source.unsplash.com/random/1920x1080/?campus'); */
  /* background-size: cover; */
}

.login-content {
  text-align: center;
}

.login-title h1 {
  font-size: 32px;
  color: #303133;
  margin-bottom: 10px;
  font-weight: 600;
  letter-spacing: 2px;
}
.login-title p {
  color: #606266;
  margin-bottom: 40px;
  font-size: 14px;
  text-transform: uppercase;
  letter-spacing: 1px;
}

.login-card {
  width: 420px;
  margin: 0 auto;
  border-radius: 8px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
}

.role-tabs {
  margin-bottom: 20px;
}

.custom-tab-label {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 16px;
}

.login-form {
  padding: 0 20px 20px;
}

.login-button {
  width: 100%;
  padding: 20px 0;
  font-size: 16px;
  letter-spacing: 4px;
}
</style>
