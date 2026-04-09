<template>
  <div class="attendance">
    <el-card class="checkin-card">
      <template #header>
        <div class="card-header">
          <span>今日打卡</span>
        </div>
      </template>
      <div class="checkin-content">
        <div class="checkin-info">
          <p>当前时间：{{ currentTime }}</p>
          <p>上班时间：{{ ruleStatus.workStartTime || '09:00' }}</p>
          <p>下班时间：{{ ruleStatus.workEndTime || '18:00' }}</p>
          <p>今日状态：{{ ruleStatus.message || todayStatus }}</p>
        </div>
        <div class="checkin-buttons">
          <el-button 
            v-if="!ruleStatus.hasCheckIn" 
            type="primary" 
            size="large" 
            :disabled="!ruleStatus.canCheckIn"
            @click="handleCheckIn"
          >
            <el-icon><Check /></el-icon>
            {{ ruleStatus.canCheckIn ? '上班打卡' : '不在规定时间，无法打卡' }}
          </el-button>
          <el-button 
            v-else-if="!ruleStatus.hasCheckOut" 
            type="success" 
            size="large" 
            :disabled="!ruleStatus.canCheckOut"
            @click="handleCheckOut"
          >
            <el-icon><Check /></el-icon>
            {{ ruleStatus.canCheckOut ? '下班打卡' : '未到下班时间' }}
          </el-button>
          <el-button 
            v-else 
            type="info" 
            size="large" 
            disabled
          >
            <el-icon><Check /></el-icon>
            今日已完成打卡
          </el-button>
        </div>
      </div>
    </el-card>

    <el-card class="record-card">
      <template #header>
        <div class="card-header">
          <span>考勤记录</span>
          <div class="header-actions">
            <el-date-picker
              v-model="selectedMonth"
              type="month"
              placeholder="选择月份"
              @change="getAttendanceRecords"
            />
          </div>
        </div>
      </template>
      <div class="record-content">
        <el-table :data="attendanceRecords" style="width: 100%">
          <el-table-column prop="workDate" label="日期" width="120">
            <template #default="scope">
              {{ formatDate(scope.row.workDate) }}
            </template>
          </el-table-column>
          <el-table-column prop="checkInTime" label="上班时间" width="120">
            <template #default="scope">
              {{ scope.row.checkInTime || '未打卡' }}
            </template>
          </el-table-column>
          <el-table-column prop="checkOutTime" label="下班时间" width="120">
            <template #default="scope">
              {{ scope.row.checkOutTime || '未打卡' }}
            </template>
          </el-table-column>
          <el-table-column prop="status" label="状态">
            <template #default="scope">
              <el-tag :type="getStatusType(scope.row.status)">{{ scope.row.status }}</el-tag>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </el-card>

    <el-card class="stats-card">
      <template #header>
        <div class="card-header">
          <span>考勤统计</span>
        </div>
      </template>
      <div class="stats-content">
        <div class="stats-item">
          <div class="stats-value">{{ stats.normal }}</div>
          <div class="stats-label">正常</div>
        </div>
        <div class="stats-item">
          <div class="stats-value">{{ stats.late }}</div>
          <div class="stats-label">迟到</div>
        </div>
        <div class="stats-item">
          <div class="stats-value">{{ stats.earlyLeave }}</div>
          <div class="stats-label">早退</div>
        </div>
        <div class="stats-item">
          <div class="stats-value">{{ stats.absent }}</div>
          <div class="stats-label">缺勤</div>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Check } from '@element-plus/icons-vue'
import {getAttendanceRuleStatus, checkInOut, getMonthlyAttendance, getTodayAttendance} from "@/api/attendance-api";

const currentTime = ref('')
const todayStatus = ref('未打卡')
const selectedMonth = ref(new Date())
const attendanceRecords = ref([])
const stats = ref({
  normal: 0,
  late: 0,
  earlyLeave: 0,
  absent: 0
})

const ruleStatus = ref({
  workStartTime: '',
  workEndTime: '',
  lateTolerance: 10,
  earlyLeaveTolerance: 10,
  canCheckIn: false,
  canCheckOut: false,
  message: '',
  hasCheckIn: false,
  hasCheckOut: false
})

const updateCurrentTime = () => {
  currentTime.value = new Date().toLocaleString('zh-CN')
}

const loadRuleStatus = async () => {
  try {
    const response = await getAttendanceRuleStatus()
    if (response.code === 200 && response.data) {
      ruleStatus.value = { ...ruleStatus.value, ...response.data }
    }
  } catch (error) {
    console.error('获取考勤规则失败:', error)
  }
}

const handleCheckIn = async () => {
  try {
    const response = await checkInOut('in')
    if (response.code === 200) {
      ElMessage.success('上班打卡成功')
      todayStatus.value = '已打卡上班'
      loadRuleStatus()
      getAttendanceRecords()
    } else {
      ElMessage.error(response.message || '打卡失败')
    }
  } catch (error: any) {
    ElMessage.error(error.response?.data?.message || '打卡失败，请重试')
  }
}

const handleCheckOut = async () => {
  try {
    const response = await checkInOut('out')
    if (response.code === 200) {
      ElMessage.success('下班打卡成功')
      todayStatus.value = '已完成今日打卡'
      loadRuleStatus()
      getAttendanceRecords()
    } else {
      ElMessage.error(response.message || '打卡失败')
    }
  } catch (error: any) {
    ElMessage.error(error.response?.data?.message || '打卡失败，请重试')
  }
}

const getAttendanceRecords = async () => {
  const year = selectedMonth.value.getFullYear()
  const month = selectedMonth.value.getMonth() + 1
  
  try {
    // 调用API获取考勤记录
    const response = await getMonthlyAttendance(year, month)
    if (response.code === 200) {
      attendanceRecords.value = response.data
      calculateStats()
    }
  } catch (error) {
    ElMessage.error('获取考勤记录失败')
  }
}

const getTodayAttendanceStatus = async () => {
  await loadRuleStatus()
}

const calculateStats = () => {
  stats.value = {
    normal: 0,
    late: 0,
    earlyLeave: 0,
    absent: 0
  }
  
  attendanceRecords.value.forEach(record => {
    switch (record.status) {
      case '正常':
        stats.value.normal++
        break
      case '迟到':
        stats.value.late++
        break
      case '早退':
        stats.value.earlyLeave++
        break
      case '迟到早退':
        stats.value.late++
        stats.value.earlyLeave++
        break
      case '缺勤':
        stats.value.absent++
        break
    }
  })
}

const formatDate = (dateString: string) => {
  const date = new Date(dateString)
  return date.toLocaleDateString('zh-CN', {
    month: 'numeric',
    day: 'numeric',
    weekday: 'short'
  })
}

const getStatusType = (status: string) => {
  switch (status) {
    case '正常':
      return 'success'
    case '迟到':
      return 'warning'
    case '早退':
      return 'warning'
    case '迟到早退':
      return 'danger'
    case '缺勤':
      return 'danger'
    default:
      return 'info'
  }
}

onMounted(async () => {
  updateCurrentTime()
  setInterval(updateCurrentTime, 1000)
  
  await getTodayAttendanceStatus()
  getAttendanceRecords()
})
</script>

<style lang="less" scoped>
.attendance {
  .checkin-card {
    margin-bottom: 20px;

    .checkin-content {
      .checkin-info {
        margin-bottom: 20px;
        p {
          font-size: 16px;
          color: #666;
          margin: 5px 0;
        }
      }

      .checkin-buttons {
        display: flex;
        justify-content: center;
      }
    }
  }

  .record-card {
    margin-bottom: 20px;

    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }
  }

  .stats-card {
    .stats-content {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(150px, 1fr));
      gap: 20px;

      .stats-item {
        text-align: center;

        .stats-value {
          font-size: 24px;
          font-weight: bold;
          color: #409eff;
        }

        .stats-label {
          font-size: 14px;
          color: #999;
          margin-top: 4px;
        }
      }
    }
  }
}
</style>