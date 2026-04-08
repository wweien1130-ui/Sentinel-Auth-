<template>
  <div class="dashboard">
    <el-card class="welcome-card">
      <template #header>
        <div class="card-header">
          <span>欢迎回来，{{ userInfo.name || '员工' }}</span>
        </div>
      </template>
      <div class="welcome-content">
        <p>今天是 {{ today }}，祝您工作愉快！</p>
      </div>
    </el-card>

    <div class="stats-grid">
      <el-card class="stat-card">
        <div class="stat-item">
          <el-icon class="stat-icon"><Calendar /></el-icon>
          <div class="stat-info">
            <div class="stat-value">{{ attendanceStatus }}</div>
            <div class="stat-label">今日考勤</div>
          </div>
        </div>
      </el-card>

      <el-card class="stat-card">
        <div class="stat-item">
          <el-icon class="stat-icon"><Ticket /></el-icon>
          <div class="stat-info">
            <div class="stat-value">{{ leaveCount }}</div>
            <div class="stat-label">待审批请假</div>
          </div>
        </div>
      </el-card>

      <el-card class="stat-card">
        <div class="stat-item">
          <el-icon class="stat-icon"><Money /></el-icon>
          <div class="stat-info">
            <div class="stat-value">{{ salaryStatus }}</div>
            <div class="stat-label">本月工资</div>
          </div>
        </div>
      </el-card>

      <el-card class="stat-card">
        <div class="stat-item">
          <el-icon class="stat-icon"><Clock /></el-icon>
          <div class="stat-info">
            <div class="stat-value">{{ workHours }}</div>
            <div class="stat-label">本月工作时长</div>
          </div>
        </div>
      </el-card>
    </div>

    <div class="recent-activities">
      <el-card>
        <template #header>
          <div class="card-header">
            <span>最近活动</span>
          </div>
        </template>
        <el-timeline>
          <el-timeline-item
              v-for="(activity, index) in recentActivities"
              :key="index"
              :timestamp="activity.time"
              :type="activity.type"
              :icon="activity.icon"
          >
            {{ activity.content }}
          </el-timeline-item>
        </el-timeline>
      </el-card>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { Calendar, Ticket, Money, Clock, Check, Close, Warning } from '@element-plus/icons-vue'
import { getUserProfile, getTodayAttendance, getApprovalLeaveCount, getSalaryByMonth, getAttendanceStats } from '@/api/dashboard-api'
import { ElMessage } from 'element-plus'

const userInfo = ref({ name: '员工' })
const attendanceStatus = ref('未打卡')
const leaveCount = ref(0)
const salaryStatus = ref('未发放')
const workHours = ref('0小时')

const today = computed(() => {
  return new Date().toLocaleDateString('zh-CN', {
    year: 'numeric',
    month: 'long',
    day: 'numeric',
    weekday: 'long'
  })
})

const recentActivities = ref([])

const getDashboardData = async () => {
  try {

    // 获取用户信息和最近活动
    const profileRes = await getUserProfile()
    if (profileRes.code === 200 && profileRes.data) {
      userInfo.value = profileRes.data
      if (profileRes.data.activities) {
        const iconMap: Record<string, any> = {
          success: Check,
          warning: Warning,
          info: Money
        }
        recentActivities.value = profileRes.data.activities.slice(0, 5).map((item: any) => ({
          time: item.time || '',
          type: item.type || 'info',
          icon: iconMap[item.type] || Money,
          content: item.content || ''
        }))
      }
    }

    // 获取考勤统计（工作时长）
    const statsRes = await getAttendanceStats()
    if (statsRes.code === 200 && statsRes.data) {
      workHours.value = (statsRes.data.totalHours || '0') + '小时'
    }

    // 获取今日考勤
    const attendanceRes = await getTodayAttendance()
    if (attendanceRes.code === 200 && attendanceRes.data) {
      const record = attendanceRes.data
      if (record.checkInTime && record.checkOutTime) {
        attendanceStatus.value = '已完成打卡'
      } else if (record.checkInTime) {
        attendanceStatus.value = '已上班打卡'
      } else {
        attendanceStatus.value = '未打卡'
      }
    } else {
      attendanceStatus.value = '未打卡'
    }

    // 获取待审批请假数量
    const leaveRes = await getApprovalLeaveCount()
    if (leaveRes.code === 200 && leaveRes.data) {
      leaveCount.value = leaveRes.data.length
    }

    // 获取本月工资
    const now = new Date()
    const year = now.getFullYear()
    const month = now.getMonth() + 1
    const salaryRes = await getSalaryByMonth(year, month)
    if (salaryRes.code === 200 && salaryRes.data) {
      salaryStatus.value = '已发放'
    } else {
      salaryStatus.value = '未发放'
    }

  } catch (error) {
    console.error('获取仪表盘数据失败:', error)
  }
}

onMounted(() => {
  getDashboardData()
})
</script>

<style lang="less" scoped>
.dashboard {
  .welcome-card {
    margin-bottom: 20px;

    .welcome-content {
      p {
        font-size: 16px;
        color: #666;
      }
    }
  }

  .stats-grid {
    display: grid;
    grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
    gap: 20px;
    margin-bottom: 20px;

    .stat-card {
      .stat-item {
        display: flex;
        align-items: center;

        .stat-icon {
          font-size: 32px;
          color: #409eff;
          margin-right: 20px;
        }

        .stat-info {
          .stat-value {
            font-size: 24px;
            font-weight: bold;
            color: #333;
          }

          .stat-label {
            font-size: 14px;
            color: #999;
            margin-top: 4px;
          }
        }
      }
    }
  }

  .recent-activities {
    .el-timeline {
      padding: 20px 0;

      .el-timeline-item {
        padding-bottom: 20px;

        .el-timeline-item__content {
          font-size: 14px;
          color: #666;
        }
      }
    }
  }
}
</style>