<template>
  <div class="apply-container">
    <el-card>
      <template #header>
        <el-page-header @back="$router.back()">
            <template #content>
                <div class="header-content">
                    <el-icon><EditPen /></el-icon> 请假申请
                </div>
            </template>
        </el-page-header>
      </template>

      <el-form :model="form" label-width="100px" style="max-width: 600px" :rules="rules" ref="formRef">
        <el-form-item label="请假类型" prop="requestType">
          <el-select v-model="form.requestType" placeholder="请选择请假类型">
             <el-option label="病假" value="病假" />
             <el-option label="事假" value="事假" />
          </el-select>
        </el-form-item>

        <el-form-item label="开始时间" prop="startTime">
           <el-date-picker
            v-model="form.startTime"
            type="datetime"
            placeholder="请选择开始时间"
            format="YYYY-MM-DD HH:mm:ss"
            value-format="YYYY-MM-DDTHH:mm:ss"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="结束时间" prop="endTime">
           <el-date-picker
            v-model="form.endTime"
            type="datetime"
            placeholder="请选择结束时间"
            format="YYYY-MM-DD HH:mm:ss"
            value-format="YYYY-MM-DDTHH:mm:ss"
            style="width: 100%"
          />
        </el-form-item>

        <el-form-item label="请假事由" prop="reason">
          <el-input v-model="form.reason" type="textarea" rows="4" placeholder="请详细说明请假原因" />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="submitForm" :loading="loading">提交申请</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { submitRequest } from '@/api/workflow.js'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'
import { EditPen } from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref(null)
const loading = ref(false)

const form = reactive({
  requestType: '',
  startTime: '',
  endTime: '',
  reason: ''
})

const rules = {
  requestType: [{ required: true, message: '请选择请假类型', trigger: 'change' }],
  startTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
  endTime: [{ required: true, message: '请选择结束时间', trigger: 'change' }],
  reason: [{ required: true, message: '请填写请假事由', trigger: 'blur' }]
}

const submitForm = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (valid) {
      if (new Date(form.startTime) >= new Date(form.endTime)) {
        ElMessage.warning('结束时间必须晚于开始时间')
        return
      }
      loading.value = true
      try {
        const payload = {
            userId: userStore.userInfo.id,
            userRole: userStore.userInfo.roleKey,
            type: 'leave',
            title: `${form.requestType}申请`,
            reason: form.reason,
            startTime: form.startTime,
            endTime: form.endTime
        }
        await submitRequest(payload)
        ElMessage.success('申请提交成功')
        router.push('/student/home')
      } catch (error) {
        ElMessage.error(error.message || '提交失败')
      } finally {
        loading.value = false
      }
    }
  })
}
</script>

<style scoped>
.apply-container {
  padding: 20px;
}
.header-content {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: bold;
}
</style>
