<template>
  <div class="seat-map-wrapper">
    <!-- Map Legend / Header -->
    <div class="map-header">
       <div class="legend">
           <span class="legend-item"><span class="color-box available"></span> 空闲</span>
           <span class="legend-item"><span class="color-box occupied"></span> 占用</span>
           <span class="legend-item"><span class="color-box selected"></span> 已选</span>
           <span class="legend-item"><el-icon class="icon-power"><Lightning /></el-icon> 电源座</span>
       </div>
    </div>

    <!-- Room Layout Container -->
    <div class="room-layout">
        <!-- Decoration: Windows -->
        <div class="wall-window">
             <div class="window-pane" v-for="i in 5" :key="i">
                <el-icon><View /></el-icon> 窗户
             </div>
        </div>

        <div class="inner-floor" v-loading="loading">
             <!-- Top Wall: Blackboard / Screen -->
             <div class="wall-top">
                 <div class="screen">黑板 / 屏幕</div>
             </div>

             <!-- Seat Grid -->
             <div class="seat-grid" :style="gridStyle" v-if="seats.length > 0">
                <div 
                    v-for="seat in seats" 
                    :key="seat.id" 
                    :class="['seat-unit', getSeatStatus(seat), { 'is-window': seat.type === 1 }]"
                    :style="{ gridColumn: seat.xCoord, gridRow: seat.yCoord }"
                    @click="selectSeat(seat)"
                >
                    <span class="seat-idx">{{ seat.seatNumber }}</span>
                    <el-icon v-if="seat.type === 2" class="power-icon"><Lightning /></el-icon>
                </div>
             </div>
             <el-empty v-else description="暂无座位数据" />

             <!-- Bottom Wall: Entrance -->
             <div class="wall-bottom">
                 <div class="entrance">入口 / 门</div>
                 <div class="restroom">
                    <el-icon><Male /></el-icon>
                    <el-icon><Female /></el-icon>
                    洗手间
                 </div>
             </div>
        </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { Sunny, Lightning, View, Male, Female } from '@element-plus/icons-vue'
import request from '@/utils/request'

const props = defineProps({
    assetId: {
        type: Number,
        required: true
    }
})

const emit = defineEmits(['select'])

const loading = ref(false)
const seats = ref([])
const selectedSeatId = ref(null)

const gridStyle = computed(() => {
    if (seats.value.length === 0) return {}
    const maxX = Math.max(...seats.value.map(s => s.xCoord))
    const maxY = Math.max(...seats.value.map(s => s.yCoord))
    return {
        display: 'grid',
        gridTemplateColumns: `repeat(${maxX}, 64px)`,
        gridTemplateRows: `repeat(${maxY}, 64px)`,
        gap: '12px',
        justifyContent: 'center',
        padding: '30px'
    }
})

const fetchSeats = async () => {
    loading.value = true
    try {
        const res = await request.get(`/campus/seat/list/${props.assetId}`)
        seats.value = res.data
    } catch (e) {
        console.error(e)
    } finally {
        loading.value = false
    }
}

const getSeatStatus = (seat) => {
    if (seat.status === 1) return 'occupied'
    if (selectedSeatId.value === seat.id) return 'selected'
    return 'available'
}

const selectSeat = (seat) => {
    if (seat.status === 1) return
    selectedSeatId.value = seat.id
    emit('select', seat)
}

onMounted(() => {
    fetchSeats()
})
</script>

<style scoped>
.seat-map-wrapper {
    background: #f0f2f5;
    padding: 20px;
    border-radius: 8px;
    user-select: none;
}

.map-header {
    display: flex;
    justify-content: flex-end;
    margin-bottom: 10px;
}

.legend {
    display: flex;
    gap: 15px;
    background: #fff;
    padding: 8px 15px;
    border-radius: 20px;
    font-size: 13px;
    color: #606266;
    box-shadow: 0 2px 4px rgba(0,0,0,0.05);
}
.legend-item { display: flex; align-items: center; gap: 5px; }
.color-box { width: 14px; height: 14px; border-radius: 3px; }
.color-box.available { background: #fff; border: 1px solid #dcdfe6; }
.color-box.occupied { background: #fab6b6; border: 1px solid #fab6b6; }
.color-box.selected { background: #67c23a; }
.icon-power { color: #e6a23c; }

.room-layout {
    display: flex;
    background: #fff;
    border: 4px solid #303133;
    border-radius: 4px;
    position: relative;
    min-height: 400px;
}

.wall-window {
    width: 60px;
    background: #d4e4ff;
    border-right: 2px solid #a0cfff;
    display: flex;
    flex-direction: column;
    justify-content: space-around;
    align-items: center;
    color: #409eff;
    font-size: 12px;
}
.window-pane {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 2px;
    opacity: 0.8;
}

.inner-floor {
    flex: 1;
    display: flex;
    flex-direction: column;
    position: relative;
    background-image: radial-gradient(#ebeef5 1px, transparent 1px);
    background-size: 20px 20px;
}

.wall-top {
    height: 40px;
    background: #909399;
    display: flex;
    justify-content: center;
    align-items: center;
}
.screen {
    width: 40%;
    height: 8px;
    background: #303133;
    border-radius: 2px;
    color: #fff;
    font-size: 10px;
    text-align: center;
    line-height: 8px; /* text decoration */
}

.wall-bottom {
    margin-top: auto;
    height: 50px;
    border-top: 2px solid #dcdfe6;
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 0 40px;
    background: #f5f7fa;
}
.entrance {
    background: #67c23a;
    color: #fff;
    padding: 2px 12px;
    border-radius: 4px;
    font-size: 12px;
}
.restroom {
    display: flex;
    align-items: center;
    gap: 5px;
    color: #409eff;
    font-size: 12px;
    font-weight: bold;
}

.seat-unit {
    width: 64px;
    height: 64px;
    border: 1px solid #dcdfe6;
    background: #fff;
    border-radius: 8px;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    cursor: pointer;
    transition: all 0.2s;
    position: relative;
    box-shadow: 0 2px 4px rgba(0,0,0,0.05);
}

.seat-unit:hover { transform: scale(1.05); border-color: #409eff; z-index: 1; }
.seat-unit.occupied { background: #fab6b6; color: #fff; border-color: #fab6b6; cursor: not-allowed; }
.seat-unit.selected { background: #f0f9eb; border-color: #67c23a; color: #67c23a; font-weight: bold; box-shadow: 0 0 0 2px #67c23a; }

.seat-unit.is-window::before {
    content: '靠窗';
    position: absolute;
    top: -8px;
    left: 50%;
    transform: translateX(-50%);
    background: #ecf5ff;
    color: #409eff;
    font-size: 10px;
    padding: 0 4px;
    border-radius: 4px;
    white-space: nowrap;
}

.seat-idx { font-size: 16px; font-weight: bold; }
.power-icon { font-size: 14px; color: #e6a23c; margin-top: 2px; }
</style>
