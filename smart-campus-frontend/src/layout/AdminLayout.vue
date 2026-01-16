<template>
  <div class="common-layout">
    <el-container>
      <el-aside width="220px">
        <div class="logo">Smart Campus</div>
          <el-menu
            router
            :default-active="$route.path"
            class="el-menu-vertical-demo"
            background-color="#304156"
            text-color="#bfcbd9"
            active-text-color="#409EFF"
          >
            <!-- Admin Menu -->
            <template v-if="userRole === 'admin'">
                <el-menu-item index="/admin/dashboard">
                <el-icon><Odometer /></el-icon>
                <span>仪表盘</span>
                </el-menu-item>
                <el-menu-item index="/admin/audit">
                <el-icon><Stamp /></el-icon>
                <span>系统审计</span>
                </el-menu-item>
            </template>

            <!-- Teacher Menu -->
            <template v-if="userRole === 'teacher'">
                <el-menu-item index="/teacher/assets">
                <el-icon><School /></el-icon>
                <span>资产管理</span>
                </el-menu-item>
                <el-menu-item index="/teacher/booking">
                <el-icon><Stamp /></el-icon>
                <span>预约审批</span>
                </el-menu-item>
                <el-menu-item index="/teacher/leave">
                <el-icon><Bell /></el-icon>
                <span>请假审批</span>
                </el-menu-item>
            </template>
          </el-menu>
      </el-aside>
      <el-container>
        <el-header>
          <div class="header-content">
            <el-breadcrumb separator="/">
              <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
              <el-breadcrumb-item>{{ $route.name }}</el-breadcrumb-item>
            </el-breadcrumb>
            <div class="user-info">
              <el-dropdown @command="handleCommand">
                <span class="el-dropdown-link">
                  {{ roleName }} <el-icon class="el-icon--right"><arrow-down /></el-icon>
                </span>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                    <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </div>
          </div>
        </el-header>
        <el-main>
          <router-view />
        </el-main>
      </el-container>
    </el-container>
    <SmartAssistant />
  </div>
</template>

<script setup>
import SmartAssistant from '@/components/SmartAssistant.vue'
import { useUserStore } from '@/stores/user'
import { computed } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()
const userStore = useUserStore()
const userRole = computed(() => userStore.userInfo?.roleKey)

const roleName = computed(() => {
    const map = {
        student: '同学',
        counselor: '老师', // Or 辅导员
        teacher: '老师',
        admin: '管理员'
    }
    const suffix = map[userRole.value] || ''
    const name = userStore.userInfo?.realName || userStore.userInfo?.username || '用户'
    
    // Add Profile Info
    let extra = ''
    if (userRole.value === 'student' && userStore.userInfo?.studentProfile) {
        extra = ` (${userStore.userInfo.studentProfile.studentNumber})`
    } else if (userRole.value === 'teacher' && userStore.userInfo?.teacherProfile) {
        extra = ` (${userStore.userInfo.teacherProfile.title})`
    }
    
    return `${name}${suffix}${extra}`
})

const handleCommand = (command) => {
    if (command === 'logout') {
        userStore.logout()
        router.push('/login')
    }
}

</script>

<style scoped>
.common-layout, .el-container {
  height: 100vh;
}
.el-aside {
  background-color: #304156;
  color: #333;
}
.logo {
  height: 60px;
  line-height: 60px;
  text-align: center;
  color: #fff;
  font-weight: bold;
  font-size: 20px;
}
.el-header {
  background-color: #fff;
  box-shadow: 0 1px 4px rgba(0,21,41,.08);
  display: flex;
  align-items: center;
  padding: 0 20px;
}
.header-content {
  width: 100%;
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.el-menu {
  border-right: none;
}
</style>
