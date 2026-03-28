<template>
  <div class="user-statistics">
    <h2>系统数据统计</h2>
    
    <!-- 系统概览 -->
    <div class="section">
      <h3>系统概览</h3>
      <div class="statistics-container">
        <div class="stat-card">
          <div class="stat-title">总用户数</div>
          <div class="stat-value">{{ statistics.totalUsers }}</div>
        </div>
        <div class="stat-card">
          <div class="stat-title">活跃用户数</div>
          <div class="stat-value">{{ statistics.activeUsers }}</div>
        </div>
        <div class="stat-card">
          <div class="stat-title">在线用户数</div>
          <div class="stat-value">{{ systemStats.onlineUsers }}</div>
        </div>
        <div class="stat-card">
          <div class="stat-title">系统运行时间</div>
          <div class="stat-value">{{ systemStats.runTime }}</div>
        </div>
      </div>
    </div>
    
    <!-- 组织架构 -->
    <div class="section">
      <h3>组织架构</h3>
      <div class="statistics-container">
        <div class="stat-card">
          <div class="stat-title">角色数量</div>
          <div class="stat-value">{{ statistics.roleCount }}</div>
        </div>
        <div class="stat-card">
          <div class="stat-title">部门数量</div>
          <div class="stat-value">{{ statistics.departmentCount }}</div>
        </div>
        <div class="stat-card">
          <div class="stat-title">职位数量</div>
          <div class="stat-value">{{ statistics.positionCount }}</div>
        </div>
        <div class="stat-card">
          <div class="stat-title">权限数量</div>
          <div class="stat-value">{{ systemStats.permissionCount }}</div>
        </div>
      </div>
    </div>
    
    <!-- 用户增长 -->
    <div class="section">
      <h3>用户增长</h3>
      <div class="statistics-container">
        <div class="stat-card">
          <div class="stat-title">今日新增</div>
          <div class="stat-value">{{ statistics.todayNewUsers }}</div>
        </div>
        <div class="stat-card">
          <div class="stat-title">7天新增</div>
          <div class="stat-value">{{ statistics.sevenDaysNewUsers }}</div>
        </div>
        <div class="stat-card">
          <div class="stat-title">30天新增</div>
          <div class="stat-value">{{ statistics.thirtyDaysNewUsers }}</div>
        </div>
        <div class="stat-card">
          <div class="stat-title">本月新增</div>
          <div class="stat-value">{{ systemStats.monthlyNewUsers }}</div>
        </div>
      </div>
      
      <!-- 趋势图表 -->
      <div class="chart-container">
        <h4>用户增长趋势</h4>
        <div id="growthChart" style="width: 100%; height: 300px;"></div>
      </div>
    </div>
    
    <!-- 系统性能 -->
    <div class="section">
      <h3>系统性能</h3>
      <div class="statistics-container">
        <div class="stat-card">
          <div class="stat-title">API调用次数</div>
          <div class="stat-value">{{ systemStats.apiCalls }}</div>
        </div>
        <div class="stat-card">
          <div class="stat-title">错误率</div>
          <div class="stat-value">{{ systemStats.errorRate }}%</div>
        </div>
        <div class="stat-card">
          <div class="stat-title">平均响应时间</div>
          <div class="stat-value">{{ systemStats.avgResponseTime }}ms</div>
        </div>
        <div class="stat-card">
          <div class="stat-title">系统负载</div>
          <div class="stat-value">{{ systemStats.systemLoad }}%</div>
        </div>
      </div>
    </div>
    
    <!-- 数据存储 -->
    <div class="section">
      <h3>数据存储</h3>
      <div class="statistics-container">
        <div class="stat-card">
          <div class="stat-title">数据库大小</div>
          <div class="stat-value">{{ systemStats.dbSize }}</div>
        </div>
        <div class="stat-card">
          <div class="stat-title">文件存储</div>
          <div class="stat-value">{{ systemStats.fileStorage }}</div>
        </div>
        <div class="stat-card">
          <div class="stat-title">日志数量</div>
          <div class="stat-value">{{ systemStats.logCount }}</div>
        </div>
        <div class="stat-card">
          <div class="stat-title">备份次数</div>
          <div class="stat-value">{{ systemStats.backupCount }}</div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { userApi } from '@/api/user-api'
import * as echarts from 'echarts'

interface UserStatistics {
  totalUsers: number
  activeUsers: number
  roleCount: number
  departmentCount: number
  positionCount: number
  todayNewUsers: number
  sevenDaysNewUsers: number
  thirtyDaysNewUsers: number
}

interface SystemStats {
  onlineUsers: number
  runTime: string
  permissionCount: number
  monthlyNewUsers: number
  apiCalls: number
  errorRate: number
  avgResponseTime: number
  systemLoad: number
  dbSize: string
  fileStorage: string
  logCount: number
  backupCount: number
}

const statistics = ref<UserStatistics>({
  totalUsers: 0,
  activeUsers: 0,
  roleCount: 0,
  departmentCount: 0,
  positionCount: 0,
  todayNewUsers: 0,
  sevenDaysNewUsers: 0,
  thirtyDaysNewUsers: 0
})

const systemStats = ref<SystemStats>({
  onlineUsers: 5,
  runTime: '7天12小时',
  permissionCount: 20,
  monthlyNewUsers: 35,
  apiCalls: 12500,
  errorRate: 0.5,
  avgResponseTime: 120,
  systemLoad: 15,
  dbSize: '128MB',
  fileStorage: '2.5GB',
  logCount: 8500,
  backupCount: 12
})

// 获取统计数据
const getStatistics = async () => {
  try {
    const response = await userApi.getUserStatistics()
    if (response.code === 200) {
      statistics.value = response.data
      renderGrowthChart()
    }
  } catch (error) {
    console.error('获取统计数据失败:', error)
  }
}

// 渲染增长趋势图表
const renderGrowthChart = () => {
  const chartDom = document.getElementById('growthChart')
  if (!chartDom) return
  
  const myChart = echarts.init(chartDom)
  
  const option = {
    tooltip: {
      trigger: 'axis'
    },
    legend: {
      data: ['新增用户数']
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: ['今日', '7天内', '30天内', '本月']
    },
    yAxis: {
      type: 'value'
    },
    series: [
      {
        name: '新增用户数',
        type: 'line',
        stack: 'Total',
        data: [
          statistics.value.todayNewUsers,
          statistics.value.sevenDaysNewUsers,
          statistics.value.thirtyDaysNewUsers,
          systemStats.value.monthlyNewUsers
        ],
        areaStyle: {}
      }
    ]
  }
  
  myChart.setOption(option)
  
  // 响应式处理
  window.addEventListener('resize', () => {
    myChart.resize()
  })
}

onMounted(() => {
  getStatistics()
})
</script>

<style scoped>
.user-statistics {
  padding: 20px;
  background-color: #f5f7fa;
  min-height: 100vh;
}

h2 {
  margin-bottom: 20px;
  color: #303133;
  font-size: 24px;
}

h3 {
  margin-bottom: 15px;
  color: #303133;
  font-size: 18px;
}

h4 {
  margin-bottom: 15px;
  color: #606266;
  font-size: 16px;
}

.section {
  margin-bottom: 30px;
  background-color: #fff;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.statistics-container {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 20px;
  margin-bottom: 20px;
}

.stat-card {
  background-color: #f8f9fa;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
  border-left: 4px solid #1890ff;
}

.stat-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.15);
  background-color: #fff;
}

.stat-title {
  font-size: 14px;
  color: #909399;
  margin-bottom: 10px;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
}

.chart-container {
  background-color: #f8f9fa;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
  margin-top: 20px;
}
</style>
