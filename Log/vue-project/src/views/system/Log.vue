<template>
  <div class="system-log-container">
    <div class="page-header">
      <h2>系统日志</h2>
      <p>系统操作日志管理</p>
    </div>

    <el-card class="log-card">
      <template #header>
        <div class="card-header">
          <span>日志查询</span>
        </div>
      </template>

      <div class="log-search">
        <el-form :inline="true" :model="searchForm" class="demo-form-inline">
          <el-form-item label="操作类型">
            <el-select v-model="searchForm.actionType" placeholder="请选择操作类型">
              <el-option label="所有类型" value="" />
              <el-option label="登录" value="LOGIN" />
              <el-option label="修改密码" value="PASSWORD_CHANGE" />
              <el-option label="安全设置" value="SECURITY_SETTINGS" />
              <el-option label="系统设置" value="SYSTEM_SETTINGS" />
            </el-select>
          </el-form-item>

          <el-form-item label="操作结果">
            <el-select v-model="searchForm.result" placeholder="请选择操作结果">
              <el-option label="所有结果" value="" />
              <el-option label="成功" value="SUCCESS" />
              <el-option label="失败" value="FAILED" />
            </el-select>
          </el-form-item>

          <el-form-item label="操作时间">
            <el-date-picker
              v-model="searchForm.dateRange"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              value-format="YYYY-MM-DD"
            />
          </el-form-item>

          <el-form-item>
            <el-button type="primary" @click="handleSearch">
              <el-icon><Search /></el-icon>
              查询
            </el-button>
            <el-button @click="handleReset">
              重置
            </el-button>
          </el-form-item>
        </el-form>
      </div>

      <div class="log-list">
        <el-table :data="logList" style="width: 100%">
          <el-table-column prop="actionTime" label="操作时间" width="180" />
          <el-table-column prop="actionType" label="操作类型" width="120" />
          <el-table-column prop="actionDesc" label="操作描述" />
          <el-table-column prop="ipAddress" label="IP地址" width="120" />
          <el-table-column prop="deviceInfo" label="设备信息" width="150" />
          <el-table-column prop="result" label="操作结果" width="80">
            <template #default="scope">
              <el-tag :type="scope.row.result === 'SUCCESS' ? 'success' : 'danger'">
                {{ scope.row.result === 'SUCCESS' ? '成功' : '失败' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="failureReason" label="失败原因" />
        </el-table>
      </div>

      <div class="pagination-container">
        <el-pagination
          v-model:current-page="logPage.current"
          v-model:page-size="logPage.size"
          :page-sizes="[10, 20, 50]"
          :total="logPage.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <el-card class="log-card">
      <template #header>
        <div class="card-header">
          <span>日志管理</span>
        </div>
      </template>

      <div class="log-actions">
        <el-button type="warning" @click="handleExport">
          <el-icon><Download /></el-icon>
          导出日志
        </el-button>
        <el-button type="danger" @click="handleClean">
          <el-icon><Delete /></el-icon>
          清理日志
        </el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Download, Delete } from '@element-plus/icons-vue'
import {systemApi} from "@/api/system-api.ts";

// 日志列表
const logList = ref([

  {
    id: 1,
    actionTime: '',
    actionType: '',
    actionDesc: '',
    ipAddress: '',
    deviceInfo: '',
    result: '',
    failureReason: ''
  }

  // {
  //   id: 1,
  //   actionTime: '2026-03-07 15:30:22',
  //   actionType: 'LOGIN',
  //   actionDesc: '用户登录系统',
  //   ipAddress: '192.168.1.100',
  //   deviceInfo: 'Windows Chrome',
  //   result: 'SUCCESS',
  //   failureReason: ''
  // },
  // {
  //   id: 2,
  //   actionTime: '2026-03-07 14:25:10',
  //   actionType: 'CHANGE_PASSWORD',
  //   actionDesc: '修改密码',
  //   ipAddress: '192.168.1.100',
  //   deviceInfo: 'Windows Chrome',
  //   result: 'SUCCESS',
  //   failureReason: ''
  // },
  // {
  //   id: 3,
  //   actionTime: '2026-03-07 13:45:33',
  //   actionType: 'SECURITY_SETTINGS',
  //   actionDesc: '更新安全设置',
  //   ipAddress: '192.168.1.100',
  //   deviceInfo: 'Windows Chrome',
  //   result: 'SUCCESS',
  //   failureReason: ''
  // },
  // {
  //   id: 4,
  //   actionTime: '2026-03-07 12:15:47',
  //   actionType: 'SYSTEM_SETTINGS',
  //   actionDesc: '更新系统设置',
  //   ipAddress: '192.168.1.100',
  //   deviceInfo: 'Windows Chrome',
  //   result: 'SUCCESS',
  //   failureReason: ''
  // },
  // {
  //   id: 5,
  //   actionTime: '2026-03-07 11:05:22',
  //   actionType: 'LOGIN',
  //   actionDesc: '用户登录系统',
  //   ipAddress: '192.168.1.101',
  //   deviceInfo: 'Mac Safari',
  //   result: 'FAILED',
  //   failureReason: '密码错误'
  // }
])

// 搜索表单
const searchForm = reactive({
  actionType: '',
  result: '',
  dateRange: []
})

// 分页信息
const logPage = reactive({
  current: 1,
  size: 10,
  total: 50
})

// 查询日志
const handleSearch = async () => {
  try {
    // 模拟查询操作
    console.log('查询日志:', searchForm)

    // 将dateRange转换为startTime和endTime
    const searchParams = {
      ...searchForm,
      startTime: searchForm.dateRange && searchForm.dateRange.length > 0 ? searchForm.dateRange[0] : null,
      endTime: searchForm.dateRange && searchForm.dateRange.length > 1 ? searchForm.dateRange[1] : null,
    }

    // 删除dateRange字段，避免后端混淆
    delete searchParams.dateRange

    // 实际项目中这里应该调用后端API
    const response = await systemApi.searchSystemLogs(searchParams, logPage.current, logPage.size)
    logList.value = response.data.list || []
    logPage.total = response.data.total || 0

    ElMessage.success('查询成功')
  } catch (error) {
    ElMessage.error('查询失败')
  }
}

// 重置搜索
const handleReset = () => {
  searchForm.actionType = ''
  searchForm.result = ''
  searchForm.dateRange = []
  logPage.current = 1
  loadLogs() // 重置后加载所有日志
}

// 导出日志
const handleExport = async () => {
  try {
    // 模拟导出操作
    console.log('导出日志')

    // 将dateRange转换为startTime和endTime
    const exportParams = {
      ...searchForm,
      startTime: searchForm.dateRange && searchForm.dateRange.length > 0 ? searchForm.dateRange[0] : null,
      endTime: searchForm.dateRange && searchForm.dateRange.length > 1 ? searchForm.dateRange[1] : null,
    }

    // 删除dateRange字段，避免后端混淆
    delete exportParams.dateRange

    // 实际项目中这里应该调用后端API
    await systemApi.exportSystemLogs(exportParams)

    ElMessage.success('导出成功')
  } catch (error) {
    ElMessage.error('导出失败')
  }
}

// 清理日志
const handleClean = () => {
  ElMessageBox.confirm(
    '确定要清理系统日志吗？清理后将无法恢复！',
    '警告',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      // 模拟清理操作
      console.log('清理日志')

      // 实际项目中这里应该调用后端API
      await systemApi.cleanSystemLogs(30) // 清理30天前的日志

      ElMessage.success('清理成功')
      loadLogs() // 重新加载日志
    } catch (error) {
      ElMessage.error('清理失败')
    }
  }).catch(() => {
    // 用户取消操作
  })
}

// 分页处理
const handleSizeChange = (size: number) => {
  logPage.size = size
  logPage.current = 1
  handleSearch()
}

const handleCurrentChange = (current: number) => {
  logPage.current = current
  handleSearch()
}

// 加载日志数据
const loadLogs = async () => {
  try {
    // 模拟加载操作
    console.log('加载日志数据')

    // 实际项目中这里应该调用后端API
    const response = await systemApi.getSystemLogs(logPage.current, logPage.size)
    logList.value = response.data.list || []
    logPage.total = response.data.total || 0
  } catch (error) {
    ElMessage.error('加载日志失败')
  }
}

// 组件挂载时加载数据
onMounted(() => {
  loadLogs()
})
</script>

<style scoped lang="less">
.system-log-container {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.page-header {
  margin-bottom: 30px;

  h2 {
    margin: 0 0 10px 0;
    color: #303133;
  }

  p {
    margin: 0;
    color: #909399;
    font-size: 14px;
  }
}

.log-card {
  margin-bottom: 20px;

  .card-header {
    font-weight: 600;
    font-size: 14px;
  }

  .log-search {
    margin-bottom: 20px;
  }

  .log-list {
    margin-bottom: 20px;
  }

  .log-actions {
    display: flex;
    gap: 10px;
  }

  .pagination-container {
    display: flex;
    justify-content: center;
    margin-top: 20px;
  }
}

@media (max-width: 768px) {
  .system-log-container {
    padding: 10px;
  }

  .log-actions {
    flex-direction: column;
  }

  .demo-form-inline {
    display: flex;
    flex-direction: column;
    gap: 10px;
    align-items: flex-start;
  }
}
</style>
