<template>
  <div class="app-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>校园资产管理</span>
          <el-button type="primary" @click="handleAdd">添加资产</el-button>
        </div>
      </template>

      <el-table :data="tableData" style="width: 100%" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="assetName" label="资产名称" width="150" />
        <el-table-column prop="category" label="分类" width="100">
          <template #default="scope">
            <el-tag v-if="scope.row.category === 1">教室</el-tag>
            <el-tag v-else-if="scope.row.category === 2" type="success">会议室</el-tag>
            <el-tag v-else-if="scope.row.category === 3" type="warning">实验室</el-tag>
            <el-tag v-else type="info">设备</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="描述" show-overflow-tooltip />
        <el-table-column prop="location" label="位置" width="120" />
        <el-table-column prop="capacity" label="容量" width="80" />
        <el-table-column prop="status" label="状态" width="100">
           <template #default="scope">
            <el-tag v-if="scope.row.status === 0" type="success">空闲</el-tag>
            <el-tag v-else-if="scope.row.status === 1" type="warning">占用</el-tag>
            <el-tag v-else type="danger">维修中</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="240" fixed="right">
          <template #default="scope">
            <el-button 
                size="small" 
                :type="scope.row.status === 0 ? 'warning' : 'success'" 
                @click="handleToggleLock(scope.row)"
            >
                {{ scope.row.status === 0 ? '锁定' : '解锁' }}
            </el-button>
            <el-button size="small" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(scope.row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑资产' : '添加资产'" width="500px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="资产名称">
          <el-input v-model="form.assetName" placeholder="请输入资产名称" />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="form.category" placeholder="请选择分类">
            <el-option label="教室" :value="1" />
            <el-option label="会议室" :value="2" />
            <el-option label="实验室" :value="3" />
            <el-option label="设备" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="2" placeholder="请输入资源描述" />
        </el-form-item>
        <el-form-item label="位置">
           <el-input v-model="form.location" placeholder="请输入位置" />
        </el-form-item>
         <el-form-item label="容量">
           <el-input-number v-model="form.capacity" :min="0" />
        </el-form-item>
        <el-form-item label="状态">
           <el-select v-model="form.status" placeholder="请选择状态">
            <el-option label="空闲" :value="0" />
            <el-option label="占用" :value="1" />
            <el-option label="维修中" :value="2" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { listAssets, addAsset, updateAsset, deleteAsset } from '@/api/asset'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const tableData = ref([])
const dialogVisible = ref(false)
const form = reactive({
  id: null,
  assetName: '',
  category: 1,
  description: '',
  imageUrl: '',
  location: '',
  capacity: 0,
  status: 0
})

const fetchData = async () => {
  loading.value = true
  try {
    const res = await listAssets()
    tableData.value = res.data
  } finally {
    loading.value = false
  }
}

const handleAdd = () => {
  form.id = null
  form.assetName = ''
  form.category = 1
  form.description = ''
  form.imageUrl = ''
  form.location = ''
  form.capacity = 0
  form.status = 0
  dialogVisible.value = true
}

const handleEdit = (row) => {
  Object.assign(form, row)
  dialogVisible.value = true
}

const handleDelete = (id) => {
  ElMessageBox.confirm('确定要删除这条记录吗？', '警告', {
    type: 'warning',
    confirmButtonText: '确定',
    cancelButtonText: '取消'
  }).then(async () => {
    await deleteAsset(id)
    ElMessage.success('删除成功')
    fetchData()
  })
}

const handleToggleLock = async (row) => {
    const newStatus = row.status === 0 ? 1 : 0 // 0=Free, 1=Occupied/Locked
    const actionText = row.status === 0 ? '锁定' : '解锁'
    
    try {
        await updateAsset({ ...row, status: newStatus })
        ElMessage.success(`${actionText}成功`)
        fetchData()
    } catch (e) {
        ElMessage.error(`${actionText}失败`)
    }
}

const handleSubmit = async () => {
  if (form.id) {
    await updateAsset(form)
  } else {
    await addAsset(form)
  }
  ElMessage.success(form.id ? '更新成功' : '添加成功')
  dialogVisible.value = false
  fetchData()
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
