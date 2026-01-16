<template>
  <div class="app-container">
    <el-card header="审批中心">
      <el-table :data="tableData" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="userId" label="申请人ID" width="100" />
        <el-table-column prop="type" label="类型" width="100">
          <template #default="scope">
            <el-tag v-if="scope.row.type === 'leave'">请假</el-tag>
            <el-tag v-else-if="scope.row.type === 'booking'" type="success">预约</el-tag>
            <el-tag v-else-if="scope.row.type === 'repair'" type="warning">报修</el-tag>
            <el-tag v-else type="info">{{ scope.row.type }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="title" label="标题" show-overflow-tooltip />
        <el-table-column prop="reason" label="申请理由" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
             <el-tag v-if="scope.row.status === 'pending'">待审</el-tag>
             <el-tag v-else-if="scope.row.status === 'approved'" type="success">通过</el-tag>
             <el-tag v-else-if="scope.row.status === 'rejected'" type="danger">驳回</el-tag>
             <el-tag v-else type="info">{{ scope.row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作/审批意见" width="220">
          <template #default="scope">
            <div v-if="scope.row.status === 'pending'">
              <el-button size="small" type="success" @click="handleAudit(scope.row.id, 'approved')">通过</el-button>
              <el-button size="small" type="danger" @click="handleAudit(scope.row.id, 'rejected')">驳回</el-button>
            </div>
            <span v-else>{{ scope.row.auditComment || '已处理' }}</span>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { listRequests, auditRequest } from '@/api/workflow'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const tableData = ref([])

const fetchData = async () => {
  loading.value = true
  try {
    const res = await listRequests()
    tableData.value = res.data
  } finally {
    loading.value = false
  }
}

const handleAudit = (id, result) => {
  ElMessageBox.prompt('请输入审批意见', '审批', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
  }).then(async ({ value }) => {
    await auditRequest({
      requestId: id,
      result: result,
      comment: value || (result === 'approved' ? '同意' : '不同意'),
      auditorId: 1 // Mock Admin ID
    })
    ElMessage.success('审批成功')
    fetchData()
  })
}

onMounted(() => {
  fetchData()
})
</script>
