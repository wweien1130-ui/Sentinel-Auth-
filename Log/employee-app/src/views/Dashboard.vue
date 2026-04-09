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

    <div class="dashboard-content">
      <el-row :gutter="20">
        <el-col :span="12">
          <el-card class="department-card">
            <template #header>
              <div class="card-header">
                <span>部门人员分布</span>
              </div>
            </template>
            <div class="department-list">
              <div v-for="dept in departmentDist" :key="dept.name" class="department-item">
                <span class="dept-name">{{ dept.name }}</span>
                <el-progress :percentage="getDeptPercentage(dept.value)" :stroke-width="10" />
                <span class="dept-count">{{ dept.value }}人</span>
              </div>
            </div>
          </el-card>
        </el-col>

        <el-col :span="12">
          <el-card>
            <template #header>
              <div class="card-header">
                <span>最近操作</span>
              </div>
            </template>
            <el-timeline>
              <el-timeline-item
                v-for="(activity, index) in recentOperations"
                :key="index"
                :timestamp="activity.operationTime"
                :type="getOperationType(activity.operationType)"
                :icon="activity.icon"
              >
                <div class="operation-content">
                  <span class="operator">{{ activity.operator }}</span>
                  <span class="action">{{ activity.operationContent }}</span>
                </div>
              </el-timeline-item>
              <el-timeline-item v-if="recentOperations.length === 0" type="info">
                暂无操作记录
              </el-timeline-item>
            </el-timeline>
          </el-card>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { Calendar, Ticket, Money, Clock, Check, Close, Warning } from '@element-plus/icons-vue'
import { getUserProfile, getTodayAttendance, getApprovalLeaveCount, getSalaryByMonth, getAttendanceStats, getDepartmentDistribution, getRecentOperationLogs } from '@/api/dashboard-api'
import { ElMessage } from 'element-plus'

const userInfo = ref({ name: '员工' })
const attendanceStatus = ref('未打卡')
const leaveCount = ref(0)
const salaryStatus = ref('未发放')
const workHours = ref('0小时')
const departmentDist = ref<Array<{ name: string; value: number }>>([])
const recentOperations = ref<any[]>([])

const today = computed(() => {
  return new Date().toLocaleDateString('zh-CN', {
    year: 'numeric',
    month: 'long',
    day: 'numeric',
    weekday: 'long'
  })
})

const recentActivities = ref([])

const maxDeptCount = computed(() => {
  if (departmentDist.value.length === 0) return 0
  return Math.max(...departmentDist.value.map(d => d.value))
})

const getDeptPercentage = (value: number) => {
  if (maxDeptCount.value === 0) return 0
  return Math.round((value / maxDeptCount.value) * 100)
}

const getOperationType = (operationType: string) => {
  const typeMap: Record<string, string> = {
    create: 'success',
    add: 'success',
    update: 'primary',
    modify: 'primary',
    delete: 'danger',
    remove: 'danger',
    login: 'warning',
    logout: 'warning',
    select: 'info',
    query: 'info'
  }
  return typeMap[operationType?.toLowerCase()] || 'info'
}

const formatOperationTime = (time: string) => {
  if (!time) return ''
  const date = new Date(time)
  return date.toLocaleString('zh-CN', {
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

const getDashboardData = async () => {
  try {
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

    const statsRes = await getAttendanceStats()
    if (statsRes.code === 200 && statsRes.data) {
      workHours.value = (statsRes.data.totalHours || '0') + '小时'
    }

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

    const leaveRes = await getApprovalLeaveCount()
    if (leaveRes.code === 200 && leaveRes.data) {
      leaveCount.value = leaveRes.data.length
    }

    const now = new Date()
    const year = now.getFullYear()
    const month = now.getMonth() + 1
    try {
      const salaryRes = await getSalaryByMonth(year, month)
      if (salaryRes.code === 200 && salaryRes.data) {
        salaryStatus.value = '已发放'
      } else {
        salaryStatus.value = '未发放'
      }
    } catch (e) {
      salaryStatus.value = '未发放'
    }

    try {
      const deptRes = await getDepartmentDistribution()
      if (deptRes.code === 200 && deptRes.data) {
        departmentDist.value = deptRes.data.filter((d: any) => d.value > 0)
      }
    } catch (e) {
      console.warn('获取部门分布失败')
    }

    try {
      const logRes = await getRecentOperationLogs(10)
      if (logRes.code === 200 && logRes.data) {
        recentOperations.value = logRes.data.map((log: any) => ({
          ...log,
          operationTime: formatOperationTime(log.operationTime)
        }))
      }
    } catch (e) {
      console.warn('获取操作日志失败')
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

  .dashboard-content {
    margin-top: 20px;

    .department-card {
      .department-list {
        max-height: 400px;
        overflow-y: auto;

        .department-item {
          display: flex;
          align-items: center;
          margin-bottom: 16px;
          padding: 8px 0;

          .dept-name {
            width: 80px;
            font-size: 14px;
            color: #333;
            flex-shrink: 0;
          }

          .el-progress {
            flex: 1;
            margin: 0 12px;
          }

          .dept-count {
            width: 50px;
            text-align: right;
            font-size: 14px;
            color: #666;
            flex-shrink: 0;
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

    .operation-content {
      .operator {
        font-weight: bold;
        color: #409eff;
        margin-right: 8px;
      }

      .action {
        color: #666;
      }
    }
  }
}
</style>