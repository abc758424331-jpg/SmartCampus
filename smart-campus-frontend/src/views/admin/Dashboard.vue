<template>
  <div class="dashboard-container">
    <h2>综合驾驶舱</h2>
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card shadow="hover">
          <template #header>今日申请总量</template>
          <div class="stat-number">24</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <template #header>待审批事项</template>
          <div class="stat-number highlight">12</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <template #header>AI 对话活跃度</template>
          <div class="stat-number">158</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <template #header>资源利用率</template>
          <div class="stat-number">85%</div>
        </el-card>
      </el-col>
    </el-row>
    
    <el-row :gutter="20" class="mt-4">
      <el-col :span="12">
        <el-card>
          <!-- ECharts placeholder -->
          <div style="height: 300px; display: flex; align-items: center; justify-content: center; background: #f9f9f9;">
            资源热度排行 (ECharts 待集成)
          </div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <!-- ECharts placeholder -->
          <div style="height: 300px; display: flex; align-items: center; justify-content: center; background: #f9f9f9;">
            高频问答词云 (ECharts 待集成)
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<style scoped>
.dashboard-container {
  padding: 20px;
}
.mt-4 {
  margin-top: 20px;
}
.stat-number {
  font-size: 28px;
  font-weight: bold;
  text-align: center;
  color: #303133;
}
.highlight {
  color: #f56c6c;
}
</style>
