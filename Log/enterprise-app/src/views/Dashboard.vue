<template>
  <div class="dashboard">
    <el-card class="welcome-card">
      <template #header>
        <div class="card-header">
          <span>企业概览</span>
        </div>
      </template>
      <div class="welcome-content">
        <p>欢迎回来，{{ userInfo.name || '企业管理员' }}</p>
        <p>今天是 {{ today }}，祝您工作愉快！</p>
      </div>
    </el-card>

    <div class="stats-grid">
      <el-card class="stat-card">
        <div class="stat-item">
          <el-icon class="stat-icon"><UserFilled /></el-icon>
          <div class="stat-info">
            <div class="stat-value">{{ stats.employeeCount }}</div>
            <div class="stat-label">员工总数</div>
          </div>
        </div>
      </el-card>

      <el-card class="stat-card">
        <div class="stat-item">
          <el-icon class="stat-icon"><OfficeBuilding /></el-icon>
          <div class="stat-info">
            <div class="stat-value">{{ stats.departmentCount }}</div>
            <div class="stat-label">部门数量</div>
          </div>
        </div>
      </el-card>

      <el-card class="stat-card">
        <div class="stat-item">
          <el-icon class="stat-icon"><Calendar /></el-icon>
          <div class="stat-info">
            <div class="stat-value">{{ stats.attendanceRate }}%</div>
            <div class="stat-label">今日考勤率</div>
          </div>
        </div>
      </el-card>

      <el-card class="stat-card">
        <div class="stat-item">
          <el-icon class="stat-icon"><Ticket /></el-icon>
          <div class="stat-info">
            <div class="stat-value">{{ stats.leaveCount }}</div>
            <div class="stat-label">待审批请假</div>
          </div>
        </div>
      </el-card>
    </div>

    <div class="charts-grid">
      <el-card class="chart-card">
        <template #header>
          <div class="card-header">
            <span>员工考勤统计</span>
          </div>
        </template>
        <div class="chart-content">
          <div v-if="attendanceStats" class="attendance-stats">
            <div class="stats-row">
              <div class="stat-box">
                <div class="stat-num normal">{{ attendanceStats.normal || 0 }}</div>
                <div class="stat-text">正常</div>
              </div>
              <div class="stat-box">
                <div class="stat-num late">{{ attendanceStats.late || 0 }}</div>
                <div class="stat-text">迟到</div>
              </div>
              <div class="stat-box">
                <div class="stat-num early">{{ attendanceStats.earlyLeave || 0 }}</div>
                <div class="stat-text">早退</div>
              </div>
              <div class="stat-box">
                <div class="stat-num absent">{{ attendanceStats.absent || 0 }}</div>
                <div class="stat-text">缺勤</div>
              </div>
            </div>
            <div class="rate-info">
              <span class="rate-label">考勤率：</span>
              <span class="rate-value">{{ attendanceStats.attendanceRate || 0 }}%</span>
            </div>
            <div class="summary-info">
              <span>本月应打卡：{{ attendanceStats.totalEmployees || 0 }} 人 × {{ attendanceStats.workDays || 0 }} 天 = {{ (attendanceStats.totalEmployees || 0) * (attendanceStats.workDays || 0) }} 次</span>
              <span>实际打卡：{{ attendanceStats.checkedRecords || 0 }} 次</span>
            </div>
          </div>
          <el-empty v-else description="暂无考勤数据" />
        </div>
      </el-card>

      <el-card class="chart-card">
        <template #header>
          <div class="card-header">
            <span>部门人员分布</span>
          </div>
        </template>
        <div class="chart-content">
          <div v-if="departmentDist.length > 0" class="department-list">
            <div v-for="dept in departmentDist" :key="dept.name" class="department-item">
              <span class="dept-name">{{ dept.name }}</span>
              <el-progress :percentage="getDeptPercentage(dept.value)" :stroke-width="10" />
              <span class="dept-count">{{ dept.value }}人</span>
            </div>
          </div>
          <el-empty v-else description="暂无部门数据" />
        </div>
      </el-card>
    </div>

    <div class="recent-activities">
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
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { UserFilled, OfficeBuilding, Calendar, Ticket, Check, Warning, InfoFilled } from '@element-plus/icons-vue'
import { getEmployeeCount, getDepartmentCount, getTodayAttendance, getLeaveCount, getDepartmentDistribution, getRecentOperationLogs, getAttendanceStats } from '@/api/dashboard-api'

const userInfo = ref({ name: '' })
const stats = ref({
  employeeCount: 0,
  departmentCount: 0,
  attendanceRate: 0,
  leaveCount: 0
})
const departmentDist = ref<Array<{ name: string; value: number }>>([])
const recentOperations = ref<any[]>([])
const attendanceStats = ref<any>(null)

const today = computed(() => {
  return new Date().toLocaleDateString('zh-CN', {
    year: 'numeric',
    month: 'long',
    day: 'numeric',
    weekday: 'long'
  })
})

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
    //获取员工总数
    const Emcount = await getEmployeeCount()
    if(Emcount.code === 200 && Emcount.data){
      stats.value.employeeCount = Emcount.data || 0
    }



    //获取部门数量
    const Depcount = await getDepartmentCount()
    if(Depcount.code === 200 && Depcount.data){
      stats.value.departmentCount = Depcount.data || 0
    }


    //获取今日考勤率
    const attendanceRes = await getTodayAttendance()
    if(attendanceRes.code === 200 && attendanceRes.data) {
      stats.value.attendanceRate = Number((attendanceRes.data * 100).toFixed(2))
    }

    //获取待审批请假数量
    const leaveRes = await getLeaveCount()
    if(leaveRes.code === 200 && leaveRes.data) {
      stats.value.leaveCount = leaveRes.data || 0
    }

    // 获取部门人员分布
    const deptRes = await getDepartmentDistribution()
    if (deptRes.code === 200 && deptRes.data) {
      departmentDist.value = deptRes.data.filter((d: any) => d.value > 0)
    }

    // 获取考勤统计数据
    const attendanceStatsRes = await getAttendanceStats()
    if (attendanceStatsRes.code === 200 && attendanceStatsRes.data) {
      attendanceStats.value = attendanceStatsRes.data
    }

    // 获取最近操作日志
    const logRes = await getRecentOperationLogs(10)
    if (logRes.code === 200 && logRes.data) {
      recentOperations.value = logRes.data.map((log: any) => ({
        ...log,
        operationTime: formatOperationTime(log.operationTime)
      }))
    }

  }
  catch (error) {
    console.error('获取仪表盘数据失败:', error)
  }
}

onMounted(() => {
  // 这里可以获取真实数据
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
        margin: 5px 0;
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

  .charts-grid {
    display: grid;
    grid-template-columns: repeat(auto-fit, minmax(400px, 1fr));
    gap: 20px;
    margin-bottom: 20px;

    .chart-card {
      .chart-content {
        height: 300px;
        display: flex;
        align-items: center;
        justify-content: center;

        .attendance-stats {
          width: 100%;
          padding: 10px 20px;

          .stats-row {
            display: flex;
            justify-content: space-around;
            margin-bottom: 20px;

            .stat-box {
              text-align: center;
              padding: 15px 20px;
              border-radius: 8px;
              background: #f5f7fa;

              .stat-num {
                font-size: 28px;
                font-weight: bold;
                margin-bottom: 5px;

                &.normal { color: #67c23a; }
                &.late { color: #e6a23c; }
                &.early { color: #f56c6c; }
                &.absent { color: #909399; }
              }

              .stat-text {
                font-size: 14px;
                color: #666;
              }
            }
          }

          .rate-info {
            text-align: center;
            margin-bottom: 15px;
            padding: 10px;
            background: #ecf5ff;
            border-radius: 4px;

            .rate-label {
              font-size: 14px;
              color: #666;
            }

            .rate-value {
              font-size: 20px;
              font-weight: bold;
              color: #409eff;
            }
          }

          .summary-info {
            display: flex;
            justify-content: space-between;
            font-size: 12px;
            color: #999;
          }
        }

        .department-list {
          width: 100%;
          max-height: 280px;
          overflow-y: auto;
          padding: 0 10px;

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
    }
  }
}
</style>