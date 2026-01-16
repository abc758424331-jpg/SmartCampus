<template>
  <div class="dashboard-container">
    <h1>Welcome to Smart Campus</h1>
    <el-row :gutter="20">
      <el-col :span="8">
        <el-card shadow="hover">
          <template #header>
             <span>Total Assets</span>
          </template>
          <div class="stat-value">120</div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover">
          <template #header>
             <span>Pending Audits</span>
          </template>
          <div class="stat-value">5</div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover">
          <template #header>
             <span>AI Interactions</span>
          </template>
          <div class="stat-value">342</div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<style scoped>
.stat-value {
  font-size: 24px;
  font-weight: bold;
  text-align: center;
  color: #409EFF;
}
</style>
