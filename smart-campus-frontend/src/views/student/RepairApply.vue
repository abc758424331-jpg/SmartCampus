<template>
  <div class="repair-container">
    <el-card>
      <template #header>
        <el-page-header @back="$router.back()">
            <template #content>
                <div class="header-content">
                    <el-icon><Tools /></el-icon> 故障报修
                </div>
            </template>
        </el-page-header>
      </template>
      
      <el-form :model="form" label-width="100px" style="max-width: 600px">
         <el-form-item label="故障地点">
            <el-input v-model="form.location" placeholder="例如：图书馆2楼厕所" />
         </el-form-item>
         <el-form-item label="故障描述">
            <el-input v-model="form.description" type="textarea" rows="4" placeholder="请描述故障详情..." />
         </el-form-item>
         
         <el-form-item>
            <el-button type="primary" @click="submit" :loading="loading">提交报修</el-button>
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
import { Tools } from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)

const form = reactive({
    location: '',
    description: ''
})

const submit = async () => {
    if (!form.location || !form.description) {
        ElMessage.warning('请填写完整信息')
        return
    }
    
    loading.value = true
    try {
         const payload = {
            userId: userStore.userInfo.id,
            userRole: userStore.userInfo.roleKey,
            type: 'repair',
            title: `报修: ${form.location}`,
            reason: form.description
        }
        await submitRequest(payload)
        ElMessage.success('报修单已提交')
        router.push('/student/home')
    } catch (e) {
        ElMessage.error('提交失败')
    } finally {
        loading.value = false
    }
}
</script>

<style scoped>
.repair-container { padding: 20px; }
.header-content { font-weight: bold; display: flex; align-items: center; gap: 8px; }
</style>
