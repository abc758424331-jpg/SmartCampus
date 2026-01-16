<template>
  <div class="app-container">
    <el-card header="Booking Approvals (Lab/Asset Management)">
      <el-table :data="tableData" border v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="title" label="Request Title" />
        <el-table-column prop="userId" label="Applicant ID" width="120" />
        <el-table-column prop="startTime" label="Start Time" width="160" />
        <el-table-column prop="endTime" label="End Time" width="160" />
        <el-table-column prop="status" label="Status" width="100">
             <template #default="scope">
                <el-tag :type="scope.row.status === 'pending' ? 'warning' : (scope.row.status === 'approved' ? 'success' : 'danger')">
                    {{ scope.row.status }}
                </el-tag>
             </template>
        </el-table-column>
        <el-table-column label="Action" width="180">
           <template #default="scope">
             <el-button 
                v-if="scope.row.status === 'pending'"
                type="success" 
                size="small" 
                @click="handleAudit(scope.row, 'approved')">Approve</el-button>
             <el-button 
                v-if="scope.row.status === 'pending'"
                type="danger" 
                size="small" 
                @click="handleAudit(scope.row, 'rejected')">Reject</el-button>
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

// Fetch Data
const fetchData = async () => {
    loading.value = true
    try {
        const res = await listRequests()
        // Filter only 'booking' requests
        tableData.value = res.data.filter(r => r.type === 'booking')
    } catch (e) {
        ElMessage.error('Failed to load data')
    } finally {
        loading.value = false
    }
}

// Audit Action
const handleAudit = (row, status) => {
    ElMessageBox.prompt('Please enter audit comment (Optional)', 'Audit', {
        confirmButtonText: 'Confirm',
        cancelButtonText: 'Cancel',
    }).then(async ({ value }) => {
        try {
            await auditRequest({
                id: row.id,
                status: status,
                auditComment: value || (status === 'approved' ? 'Passed' : 'Rejected')
            })
            ElMessage.success('Operation successful')
            fetchData() 
        } catch (e) {
            ElMessage.error('Operation failed')
        }
    }).catch(() => {})
}

onMounted(() => {
    fetchData()
})
</script>
