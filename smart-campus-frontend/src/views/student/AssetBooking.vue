<template>
  <div class="booking-container">
    <el-card>
      <template #header>
        <el-page-header @back="$router.back()">
            <template #content>
                <div class="header-content">
                    <el-icon><Calendar /></el-icon> 资源预约
                </div>
            </template>
        </el-page-header>
      </template>

      <!-- Venue List (Level 1) -->
      <el-row :gutter="20">
          <el-col :span="8" v-for="venue in venueList" :key="venue.name">
              <el-card shadow="hover" class="venue-card" @click="openVenue(venue)">
                  <div class="venue-icon" :style="{ background: venue.color }">
                     <el-icon size="40" color="#fff"><component :is="venue.icon" /></el-icon>
                  </div>
                  <div class="venue-info">
                      <h3>{{ venue.name }}</h3>
                      <p>{{ venue.desc }}</p>
                      <el-tag size="small" type="info">{{ venue.count }} 个可用资源</el-tag>
                  </div>
              </el-card>
          </el-col>
      </el-row>
    </el-card>

    <!-- Level 2: Sub-Assets Dialog -->
    <el-dialog v-model="venueDialogVisible" :title="currentVenue?.name + ' - 资源选择'" width="800px">
        <!-- Floor Filter -->
        <div class="filter-bar" v-if="uniqueFloors.length > 0">
             <span class="label">楼层偏好：</span>
             <el-radio-group v-model="selectedFloor" size="small">
                <el-radio-button label="all">全部</el-radio-button>
                <el-radio-button v-for="f in uniqueFloors" :key="f" :label="f">{{ f }}</el-radio-button>
             </el-radio-group>
        </div>

        <el-table :data="filteredAssets" stripe style="width: 100%">
            <el-table-column prop="assetName" label="资源名称" />
            <el-table-column prop="location" label="具体位置" width="150" />
            <el-table-column prop="status" label="状态" width="100">
                <template #default="scope">
                    <el-tag :type="getStatusType(scope.row.status)">{{ getStatusText(scope.row.status) }}</el-tag>
                </template>
            </el-table-column>
            <el-table-column label="操作" width="120" align="right">
                <template #default="scope">
                     <el-button type="primary" size="small" :disabled="scope.row.status !== 0" @click="openBooking(scope.row)">
                        选择
                     </el-button>
                </template>
            </el-table-column>
        </el-table>
    </el-dialog>

    <!-- Booking Dialog -->
    <el-dialog v-model="dialogVisible" title="填写预约信息" width="500px">
       <el-form :model="form" label-width="80px">
          <el-form-item label="预约资源">
             <el-input v-model="selectedAsset.assetName" disabled />
          </el-form-item>
          
          <!-- Seat Info specific -->
          <el-form-item label="座位号" v-if="selectedSeat">
            <el-tag type="success">{{ selectedSeat.seatNumber }}</el-tag>
            <span class="ml-2 text-tips" v-if="selectedSeat.type === 1">(靠窗)</span>
            <span class="ml-2 text-tips" v-if="selectedSeat.type === 2">(带电源)</span>
          </el-form-item>

          <el-form-item label="开始时间">
            <el-date-picker
                v-model="form.startTime"
                type="datetime"
                placeholder="开始时间"
                format="YYYY-MM-DD HH:mm:ss"
                value-format="YYYY-MM-DDTHH:mm:ss"
                style="width: 100%"
             />
          </el-form-item>
          <el-form-item label="结束时间">
            <el-date-picker
                v-model="form.endTime"
                type="datetime"
                placeholder="结束时间"
                format="YYYY-MM-DD HH:mm:ss"
                value-format="YYYY-MM-DDTHH:mm:ss"
                style="width: 100%"
             />
          </el-form-item>
          <el-form-item label="用途说明">
             <el-input v-model="form.reason" type="textarea" />
          </el-form-item>
       </el-form>
       <template #footer>
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitBooking" :loading="loading">确认预约</el-button>
       </template>
    </el-dialog>

    <!-- Seat Map Dialog -->
    <el-dialog v-model="seatMapVisible" title="选择座位" width="800px" top="5vh">
        <SeatMap v-if="seatMapVisible" :assetId="selectedAsset.id" @select="handleSeatSelect" />
         <template #footer>
          <el-button @click="seatMapVisible = false">取消</el-button>
          <el-button type="primary" :disabled="!selectedSeat" @click="confirmSeatSelection">确认选择</el-button>
       </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { Calendar, Location, Reading, Monitor, Basketball, Box } from '@element-plus/icons-vue'
import { submitRequest } from '@/api/workflow.js'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'
import { listAssets } from '@/api/asset'
import SeatMap from './SeatMap.vue'

const userStore = useUserStore()
const assets = ref([])

onMounted(async () => {
    try {
        const res = await listAssets()
        assets.value = res.data
    } catch (e) {
        ElMessage.error('加载资源失败')
    }
})

// === Grouping Logic ===
const venueDialogVisible = ref(false)
const currentVenue = ref(null)

const venueList = computed(() => {
    // We group assets manually for now
    // In real app, this might come from a "Venue" table
    const groups = [
        { key: 'library', name: '图书馆', match: ['图书馆'], icon: 'Reading', color: '#409eff', desc: '自习室、研讨室、书籍借阅' },
        { key: 'lab', name: '实验楼', match: ['实验室', '机房'], icon: 'Monitor', color: '#67c23a', desc: '计算机机房、理化实验室' },
        { key: 'sports', name: '体育馆', match: ['篮球', '羽毛球', '操场', '活动中心'], icon: 'Basketball', color: '#e6a23c', desc: '各类运动场地预约' },
        { key: 'other', name: '其他资源', match: [], icon: 'Box', color: '#909399', desc: '投影仪、教具等物资' },
    ]

    return groups.map(g => {
        const count = assets.value.filter(a => {
            if (g.key === 'other') {
                // If it doesn't match any other group
                return !groups.some(og => og.key !== 'other' && og.match.some(m => a.assetName.includes(m) || a.location.includes(m)))
            }
            return g.match.some(m => a.assetName.includes(m) || a.location.includes(m))
        }).length
        return { ...g, count }
    })
})

const currentVenueAssets = computed(() => {
    if (!currentVenue.value) return []
    const g = currentVenue.value
     return assets.value.filter(a => {
            if (g.key === 'other') {
                const standardGroups = venueList.value.filter(v => v.key !== 'other')
                // Check if it belongs to any standard group
                const belongsToStandard = standardGroups.some(og => og.match.some(m => a.assetName.includes(m) || a.location.includes(m)))
                return !belongsToStandard
            }
            return g.match.some(m => a.assetName.includes(m) || a.location.includes(m))
        })
})

const selectedFloor = ref('all')

const uniqueFloors = computed(() => {
    const floors = new Set()
    currentVenueAssets.value.forEach(a => {
        // Simple regex to extract "2F", "3层" etc.
        const match = a.location.match(/(\d+[F层])/)
        if (match) floors.add(match[1])
    })
    return Array.from(floors).sort()
})

const filteredAssets = computed(() => {
    if (selectedFloor.value === 'all') return currentVenueAssets.value
    return currentVenueAssets.value.filter(a => a.location.includes(selectedFloor.value))
})

const openVenue = (venue) => {
    currentVenue.value = venue
    selectedFloor.value = 'all'
    venueDialogVisible.value = true
}
// ======================

const dialogVisible = ref(false)
const seatMapVisible = ref(false)
const selectedAsset = ref({})
const selectedSeat = ref(null)
const loading = ref(false)
const form = reactive({
    startTime: '',
    endTime: '',
    reason: ''
})

const getStatusType = (status) => {
    return status === 0 ? 'success' : 'danger'
}
const getStatusText = (status) => {
    return status === 0 ? '空闲' : '占用'
}

const openBooking = (asset) => {
    selectedAsset.value = asset
    // If it's a Library Room (category=2), show seat map
    // We assume asset category 2 is for rooms with seats.
    if (asset.category === 2) { 
        selectedSeat.value = null
        seatMapVisible.value = true
    } else {
        selectedSeat.value = null
        dialogVisible.value = true
    }
}

const handleSeatSelect = (seat) => {
    selectedSeat.value = seat
}

const confirmSeatSelection = () => {
    if (selectedSeat.value) {
        seatMapVisible.value = false
        dialogVisible.value = true
    }
}

const submitBooking = async () => {
    if (!form.startTime || !form.endTime) {
        ElMessage.warning('请选择完整的时间段')
        return
    }
    if (new Date(form.startTime) >= new Date(form.endTime)) {
        ElMessage.warning('结束时间必须晚于开始时间')
        return
    }
    loading.value = true
    try {
        const payload = {
            userId: userStore.userInfo.id,
            userRole: userStore.userInfo.roleKey,
            type: 'booking',
            title: `预约 ${selectedAsset.value.assetName}${selectedSeat.value ? ' - ' + selectedSeat.value.seatNumber : ''}`,
            reason: form.reason,
            targetId: selectedAsset.value.id,
            seatId: selectedSeat.value ? selectedSeat.value.id : null,
            startTime: form.startTime,
            endTime: form.endTime
        }
        await submitRequest(payload)
        ElMessage.success('预约申请已提交')
        dialogVisible.value = false
    } catch (e) {
        ElMessage.error('提交失败')
    } finally {
        loading.value = false
    }
}
</script>

<style scoped>
.booking-container { padding: 20px; }
.header-content { font-weight: bold; display: flex; align-items: center; gap: 8px; }

/* Venue Card Styles */
.venue-card { cursor: pointer; transition: transform 0.2s; height: 120px; display: flex; align-items: center; }
.venue-card:hover { transform: translateY(-5px); }
.venue-card :deep(.el-card__body) { display: flex; align-items: center; padding: 20px; width: 100%; }
.venue-icon { width: 60px; height: 60px; border-radius: 12px; display: flex; justify-content: center; align-items: center; margin-right: 20px; flex-shrink: 0; }
.venue-info h3 { margin: 0 0 5px 0; font-size: 18px; }
.venue-info p { margin: 0 0 10px 0; color: #909399; font-size: 13px; }

.filter-bar { margin-bottom: 20px; display: flex; align-items: center; }
.filter-bar .label { margin-right: 10px; font-weight: bold; }

.mt-2 { margin-top: 10px; }
.ml-2 { margin-left: 8px; }
.text-tips { font-size: 12px; color: #909399; }
</style>
