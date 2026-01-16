import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '../stores/user'

import Login from '../views/Login.vue'
import AdminLayout from '../layout/AdminLayout.vue'
import StudentLayout from '../layout/StudentLayout.vue'

// Admin Views
import Dashboard from '../views/admin/Dashboard.vue'
import AssetManagement from '../views/AssetManagement.vue'
import AuditCenter from '../views/AuditCenter.vue'

// Student Views (Placeholder for now)
import StudentHome from '../views/student/Home.vue'

const routes = [
    {
        path: '/',
        redirect: '/login'
    },
    {
        path: '/login',
        name: 'Login',
        component: Login
    },
    // Student Routes
    {
        path: '/student',
        component: StudentLayout,
        redirect: '/student/home',
        meta: { requiresAuth: true, role: 'student' },
        children: [
            {
                path: 'home',
                name: 'StudentHome',
                component: StudentHome,
                meta: { title: '办事大厅' }
            },
            {
                path: 'chat',
                name: 'StudentAIChat',
                component: () => import('../views/student/AIChat.vue'),
                meta: { title: 'AI 助手' }
            },
            {
                path: 'leave',
                name: 'StudentLeave',
                component: () => import('../views/student/LeaveApply.vue'),
                meta: { title: '请假申请' }
            },
            {
                path: 'booking',
                name: 'StudentBooking',
                component: () => import('../views/student/AssetBooking.vue'),
                meta: { title: '资源预约' }
            },
            {
                path: 'repair',
                name: 'StudentRepair',
                component: () => import('../views/student/RepairApply.vue'),
                meta: { title: '故障报修' }
            },
            {
                path: 'schedule',
                name: 'StudentSchedule',
                component: () => import('../views/student/Schedule.vue'),
                meta: { title: '我的课表' }
            }
        ]
    },
    // Teacher Routes
    {
        path: '/teacher',
        component: AdminLayout,
        redirect: '/teacher/assets',
        meta: { requiresAuth: true, role: 'teacher' },
        children: [
            {
                path: 'assets',
                name: 'TeacherAssets',
                component: AssetManagement,
                meta: { title: '资产管理' }
            },
            {
                path: 'booking',
                name: 'TeacherBooking',
                component: () => import('../views/teacher/BookingApproval.vue'),
                meta: { title: '预约审批' }
            },
            {
                path: 'leave',
                name: 'TeacherLeave',
                component: () => import('../views/teacher/LeaveApproval.vue'),
                meta: { title: '请假审批' }
            }
        ]
    },
    // Admin Routes
    {
        path: '/admin',
        component: AdminLayout,
        redirect: '/admin/dashboard',
        meta: { requiresAuth: true, role: 'admin' },
        children: [
            {
                path: 'dashboard',
                name: 'AdminDashboard',
                component: Dashboard,
                meta: { title: '综合驾驶舱' }
            },
            {
                path: 'audit',
                name: 'AdminAudit',
                component: AuditCenter,
                meta: { title: '系统审计' }
            }
        ]
    }
]

const router = createRouter({
    history: createWebHistory(),
    routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
    const userStore = useUserStore()
    const isAuthenticated = userStore.token
    const userRole = userStore.userInfo?.roleKey

    if (to.meta.requiresAuth && !isAuthenticated) {
        next('/login')
    } else if (to.meta.role) {
        // 简单的角色检查
        const allowedRoles = Array.isArray(to.meta.role) ? to.meta.role : [to.meta.role]
        if (userRole && !allowedRoles.includes(userRole)) {
            // 角色不匹配，踢回对应的主页
            if (userRole === 'student') next('/student/home')
            else if (userRole === 'teacher') next('/teacher/assets')
            else if (userRole === 'admin') next('/admin/dashboard')
            else next('/login')
        } else {
            next()
        }
    } else {
        next()
    }
})

export default router
