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
          <el-empty description="考勤数据图表" />
        </div>
      </el-card>

      <el-card class="chart-card">
        <template #header>
          <div class="card-header">
            <span>部门人员分布</span>
          </div>
        </template>
        <div class="chart-content">
          <el-empty description="部门分布图表" />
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
import { UserFilled, OfficeBuilding, Calendar, Ticket, Check, Warning, InfoFilled } from '@element-plus/icons-vue'
import { getEmployeeCount, getDepartmentCount, getTodayAttendance, getLeaveCount } from '@/api/dashboard-api'

const userInfo = ref({ name: '' })
const stats = ref({
  employeeCount: 0,
  departmentCount: 0,
  attendanceRate: 0,
  leaveCount: 0
})

const today = computed(() => {
  return new Date().toLocaleDateString('zh-CN', {
    year: 'numeric',
    month: 'long',
    day: 'numeric',
    weekday: 'long'
  })
})

const getDashboardData = async () =>{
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
      stats.value.attendanceRate = attendanceRes.data * 100 || 0
    }

    //获取待审批请假数量
    const leaveRes = await getLeaveCount()
    if(leaveRes.code === 200 && leaveRes.data) {
      stats.value.leaveCount = leaveRes.data || 0
    }


  }
  catch (error) {
    console.error('获取仪表盘数据失败:', error)
  }
}

const recentActivities = ref([])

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
