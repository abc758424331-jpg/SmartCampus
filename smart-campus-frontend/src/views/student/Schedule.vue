<template>
  <div class="schedule-container">
    <el-card>
      <template #header>
        <el-page-header @back="$router.back()">
            <template #content>
                <div class="header-content">
                    <el-icon><DataBoard /></el-icon> 我的课表
                </div>
            </template>
        </el-page-header>
      </template>
      
      <el-table :data="tableData" style="width: 100%" border stripe>
        <el-table-column prop="period" label="节次" width="100" align="center" />
        <el-table-column prop="mon" label="周一" align="center" />
        <el-table-column prop="tue" label="周二" align="center" />
        <el-table-column prop="wed" label="周三" align="center" />
        <el-table-column prop="thu" label="周四" align="center" />
        <el-table-column prop="fri" label="周五" align="center" />
      </el-table>
      

    </el-card>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { DataBoard } from '@element-plus/icons-vue'

const tableData = ref([
    { period: '1-2节', mon: '高等数学', tue: '大学英语', wed: '数据结构', thu: '', fri: '马克思原理' },
    { period: '3-4节', mon: '', tue: '计算机组成', wed: '体育', thu: 'Java程序设计', fri: '' },
    { period: '5-6节', mon: '操作系统', tue: '', wed: '', thu: 'Web开发技术', fri: '' },
    { period: '7-8节', mon: '', tue: '形势与政策', wed: '', thu: '', fri: '' },
])
</script>

<style scoped>
.schedule-container { padding: 20px; }
.header-content { font-weight: bold; display: flex; align-items: center; gap: 8px; }
.mt-4 { margin-top: 20px; }
</style>
