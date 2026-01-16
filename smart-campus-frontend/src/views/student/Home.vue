<template>
  <div class="student-home">
    <el-row :gutter="20">
      <el-col :span="16">
        <el-card class="mb-4">
          <template #header><span class="card-title">我的申请</span></template>
          <div v-if="requests.length > 0">
             <div v-for="req in requests" :key="req.id" class="request-item">
                <div class="req-icon" :class="req.type">
                   <el-icon v-if="req.type==='leave'"><EditPen /></el-icon>
                   <el-icon v-if="req.type==='booking'"><Calendar /></el-icon>
                   <el-icon v-if="req.type==='repair'"><Tools /></el-icon>
                </div>
                <div class="req-info">
                   <div class="req-title">{{ req.title }}</div>
                   <div class="req-time">{{ req.createTime }}</div>
                </div>
                <el-tag :type="getStatusType(req.status)" class="mr-2">{{ getStatusText(req.status) }}</el-tag>
                <el-button link type="primary" size="small" @click="viewDetail(req)">详情</el-button>
             </div>
          </div>
          <el-empty v-else description="暂无申请记录" />
        </el-card>

     <!-- Detail Dialog -->
     <el-dialog v-model="detailVisible" title="申请进度详情" width="600px">
        <div v-if="currentReq" class="detail-content">
            <el-steps :active="activeStep" finish-status="success" align-center class="mb-4">
                <el-step title="提交申请" :description="currentReq.createTime" />
                <el-step title="审批中" description="老师/管理员审核" />
                <el-step :title="resultTitle" :status="resultStatus" :description="currentReq.auditComment || '等待结果'" />
            </el-steps>

            <el-descriptions title="申请信息" :column="1" border>
                <el-descriptions-item label="申请类型">{{ getTypeName(currentReq.type) }}</el-descriptions-item>
                <el-descriptions-item label="申请标题">{{ currentReq.title }}</el-descriptions-item>
                <el-descriptions-item label="申请理由">{{ currentReq.reason }}</el-descriptions-item>
                <el-descriptions-item label="开始时间">{{ currentReq.startTime }}</el-descriptions-item>
                <el-descriptions-item label="结束时间" v-if="currentReq.endTime">{{ currentReq.endTime }}</el-descriptions-item>
                <el-descriptions-item label="通过时间" v-if="currentReq.status === 'approved' || currentReq.status === 'rejected'">
                    {{ currentReq.auditTime }}
                </el-descriptions-item>
            </el-descriptions>
        </div>
     </el-dialog>
        
        <el-card>
          <template #header><span class="card-title">推荐资源</span></template>
          <div class="resource-grid">
            <!-- 推荐 -->
            <el-card shadow="hover" v-for="asset in recommendedAssets" :key="asset.id" class="resource-item">
              <div class="resource-cover">
                 <!-- Placeholder image if none -->
                 <img v-if="asset.imageUrl" :src="asset.imageUrl" style="width:100%;height:100%;object-fit:cover;" />
              </div>
              <div class="resource-info">
                <h4>{{ asset.assetName }}</h4>
                <p>{{ asset.description}}</p>
                <el-tag size="small" :type="asset.status === 0 ? 'success' : 'info'">
                    {{ asset.status === 0 ? '空闲' : '占用' }}
                </el-tag>
              </div>
            </el-card>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="8">
        <el-card class="mb-4 profile-card">
          <div class="user-profile">
            <el-avatar :size="64" src="https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png" />
            <h3>王同学</h3>
            <p class="role-tag">计算机科学与技术 · 2023级</p>
          </div>
          <div class="ai-tags">
            <el-tag effect="plain" round class="mx-1">考研党</el-tag>
            <el-tag effect="plain" round class="mx-1">图书馆常客</el-tag>
            <el-tag effect="plain" round class="mx-1">早起鸟</el-tag>
          </div>
        </el-card>
        
        <el-card>
          <template #header><span class="card-title">快捷入口</span></template>
          <el-button-group class="w-100">
             <el-button type="primary" plain style="width: 50%" @click="handleQuickAccess('leave')">请假申请</el-button>
             <el-button type="success" plain style="width: 50%" @click="handleQuickAccess('booking')">资源预约</el-button>
          </el-button-group>
          <el-button-group class="w-100 mt-2">
             <el-button type="warning" plain style="width: 50%" @click="handleQuickAccess('repair')">故障报修</el-button>
             <el-button type="info" plain style="width: 50%" @click="handleQuickAccess('schedule')">查看课表</el-button>
          </el-button-group>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { listAssets } from '@/api/asset'
import { listRequests } from '@/api/workflow'
import { useUserStore } from '@/stores/user'
import { EditPen, Calendar, Tools } from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()
const recommendedAssets = ref([])
const requests = ref([])

onMounted(async () => {
    try {
        // Fetch Assets
        const resAssets = await listAssets()
        recommendedAssets.value = resAssets.data.slice(0, 3)

        // Fetch Requests
        const resReqs = await listRequests({ userId: userStore.userInfo.id })
        requests.value = resReqs.data
    } catch (e) {
        console.error(e)
    }
})

const getStatusType = (status) => {
    const map = { pending: 'warning', approved: 'success', rejected: 'danger', completed: 'info' }
    return map[status] || 'info'
}
const getStatusText = (status) => {
    const map = { pending: '审批中', approved: '已通过', rejected: '已驳回', completed: '已完成' }
    return map[status] || status
}

const handleQuickAccess = (type) => {
    const routeMap = {
        'leave': '/student/leave',
        'booking': '/student/booking',
        'repair': '/student/repair',
        'schedule': '/student/schedule'
    }
    const path = routeMap[type]
    if (path) {
        router.push(path)
    }
}

// === Detail Logic ===
const detailVisible = ref(false)
const currentReq = ref(null)
const activeStep = ref(1)
const resultTitle = ref('结果')
const resultStatus = ref('process')

const viewDetail = (req) => {
    currentReq.value = req
    detailVisible.value = true
    
    // Calculate Step
    if (req.status === 'pending') {
        activeStep.value = 2 // In progress
        resultTitle.value = '等待结果'
        resultStatus.value = 'wait'
    } else if (req.status === 'approved') {
        activeStep.value = 3
        resultTitle.value = '已通过'
        resultStatus.value = 'success'
    } else if (req.status === 'rejected') {
        activeStep.value = 3
        resultTitle.value = '已驳回'
        resultStatus.value = 'error'
    }
}

const getTypeName = (type) => {
    const map = { 'leave': '请假', 'booking': '预约', 'repair': '报修' }
    return map[type] || type
}
</script>

<style scoped>
.mb-4 { margin-bottom: 20px; }
.mt-2 { margin-top: 10px; }
.mx-1 { margin: 0 4px; }
.w-100 { width: 100%; }

.card-title {
  font-weight: bold;
  font-size: 16px;
}

.user-profile {
  text-align: center;
  margin-bottom: 15px;
}
.user-profile h3 {
  margin: 10px 0 5px;
}
.role-tag {
  color: #909399;
  font-size: 13px;
}
.ai-tags {
  display: flex;
  justify-content: center;
  flex-wrap: wrap;
}

.resource-grid {
  display: flex;
  gap: 15px;
}
.resource-item {
  flex: 1;
  cursor: pointer;
}
.resource-cover {
  height: 80px;
  background-color: #e6e8eb;
  border-radius: 4px;
  margin-bottom: 10px;
}
.resource-info h4 {
  margin: 0 0 5px;
  font-size: 14px;
}
.resource-info p {
  margin: 0 0 5px;
  font-size: 12px;
  color: #909399;
}

.request-item {
    display: flex;
    align-items: center;
    padding: 10px 0;
    border-bottom: 1px solid #f0f2f5;
}
.request-item:last-child { border-bottom: none; }
.req-icon {
    width: 40px; height: 40px; border-radius: 8px;
    display: flex; justify-content: center; align-items: center;
    color: #fff; margin-right: 12px;
}
.req-icon.leave { background: #409eff; }
.req-icon.booking { background: #67c23a; }
.req-icon.repair { background: #e6a23c; }

.req-info { flex: 1; }
.req-title { font-size: 14px; font-weight: 500; }
.req-time { font-size: 12px; color: #909399; margin-top: 2px; }

.mr-2 { margin-right: 8px; }
.detail-content { padding: 10px; }
</style>
