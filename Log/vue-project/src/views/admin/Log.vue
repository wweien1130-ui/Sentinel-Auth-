<template>
  <div class="admin-log">
    <el-form :inline="true">
      <!-- 操作时间范围 -->
      <el-form-item label="操作时间">
        <el-date-picker
          v-model="queryForm.startTime"
          type="datetime"
          placeholder="开始时间"
          value-format="YYYY-MM-DD HH:mm:ss"
        />
        <span style="margin: 0 8px;">至</span>
        <el-date-picker
          v-model="queryForm.endTime"
          type="datetime"
          placeholder="结束时间"
          value-format="YYYY-MM-DD HH:mm:ss"
        />
      </el-form-item>

      <!-- 操作人 -->
      <el-form-item label="操作人">
        <el-input v-model="queryForm.operator" placeholder="操作人姓名或用户名" clearable />
      </el-form-item>

      <!-- 操作类型 -->
      <el-form-item label="操作类型">
        <el-select v-model="queryForm.operationType" placeholder="选择操作类型" clearable>
          <el-option label="新增" value="create" />
          <el-option label="修改" value="update" />
          <el-option label="删除" value="delete" />
          <el-option label="查询" value="select" />
          <el-option label="登录" value="login" />
          <el-option label="登出" value="logout" />
        </el-select>
      </el-form-item>

      <!-- 操作模块 -->
      <el-form-item label="操作模块">
        <el-select v-model="queryForm.module" placeholder="选择操作模块" clearable>
          <el-option label="用户管理" value="user" />
          <el-option label="组织管理" value="organization" />
          <el-option label="系统设置" value="system" />
          <el-option label="权限管理" value="permission" />
          <el-option label="数据统计" value="statistics" />
        </el-select>
      </el-form-item>

      <!-- 操作结果 -->
      <el-form-item label="操作结果">
        <el-select v-model="queryForm.status" placeholder="选择操作结果" clearable>
          <el-option label="成功" value="success" />
          <el-option label="失败" value="failure" />
        </el-select>
      </el-form-item>

      <!-- 操作按钮 -->
      <el-form-item>
        <el-button @click="onSearch()" type="primary">查询</el-button>
        <el-button @click="resetSearch()">重置</el-button>
        <el-button @click="exportLogs()" type="success">导出</el-button>
        <el-button @click="clearAll()" type="warning">清空日志</el-button>
        <el-button @click="batchDelete()" type="danger" :disabled="selectedRows.length === 0">批量删除</el-button>
      </el-form-item>
    </el-form>

    <el-divider border-style="dashed" />

    <!-- 操作日志表格 -->
    <el-table
      border
      style="width: 100%"
      :header-cell-style="{background: '#f5f7fa'}"
      :data="logList"
      v-loading="listLoading"
      @selection-change="handleSelectionChange"
    >
      <el-table-column type="selection" width="55" />
      <el-table-column header-align="center" prop="operationTime" align="center" label="操作时间" width="160" />
      <el-table-column header-align="center" prop="operator" align="center" label="操作人" width="120" />
      <el-table-column header-align="center" prop="operationType" align="center" label="操作类型" width="100">
        <template #default="scope">
          <el-tag
            :type="getOperationTypeTag(scope.row.operationType)"
            size="small"
          >
            {{ getOperationTypeText(scope.row.operationType) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column header-align="center" prop="module" align="center" label="操作模块" width="120">
        <template #default="scope">
          <el-tag type="info" size="small">
            {{ getModuleText(scope.row.module) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column header-align="center" prop="operationContent" align="left" label="操作内容" min-width="200" show-overflow-tooltip />
      <el-table-column header-align="center" prop="ipAddress" align="center" label="IP地址" width="120" />
      <el-table-column header-align="center" prop="status" align="center" label="操作结果" width="80">
        <template #default="scope">
          <el-tag
            :type="scope.row.status === 'success' ? 'success' : 'danger'"
            size="small"
          >
            {{ scope.row.status === 'success' ? '成功' : '失败' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column header-align="center" label="操作" width="120" align="center">
        <template #default="scope">
          <el-button type="danger" size="small" @click="deleteItem(scope.row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页组件 -->
    <div style="display: flex; justify-content: flex-end; margin-top: 10px;">
      <el-pagination
        v-model:current-page="queryForm.pagenum"
        :page-size="queryForm.pagesize"
        :total="total"
        layout="prev, pager, next, jumper, sizes, total"
        :page-sizes="[10, 20, 50, 100]"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import { logApi } from '@/api/log-api'
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import Constants from '@/utils/constants'

// 定义操作日志类型（与后端实体类字段名保持一致）
interface OperationLog {
  id: number;
  operationTime: string;
  operator: string;
  operationType: string;
  module: string;
  operationContent: string;
  ipAddress: string;
  status: string;
}

// 列表数据
const logList = ref<OperationLog[]>([])
// 列表加载状态
const listLoading = ref(false)
// 列表总条数
const total = ref(0)
// 选中的行数据
const selectedRows = ref<OperationLog[]>([])

// 表单初始值
const queryFormState = {
  startTime: '',
  endTime: '',
  operationType: '',
  module: '',
  operator: '',
  status: '',
  pagenum: 1,
  pagesize: Constants.PAGE_SIZE
}

// 表单查询条件对象
const queryForm = reactive({...queryFormState})

// 获取操作日志列表
async function getList() {
  try {
    listLoading.value = true
    let responseModel = await logApi.queryPageList(queryForm, queryForm.pagenum, queryForm.pagesize)
    logList.value = responseModel.data.list || []
    total.value = Number(responseModel.data.total) || 0
  } catch(err) {
    console.error('获取操作日志列表失败:', err)
    ElMessage.error('获取操作日志列表失败')
  } finally {
    listLoading.value = false
  }
}

// 查询
function onSearch() {
  queryForm.pagenum = 1
  getList()
}

// 重置查询条件
function resetSearch() {
  Object.assign(queryForm, queryFormState)
  getList()
}

// 删除单条日志
async function deleteItem(id: number) {
  try {
    await ElMessageBox.confirm(
      '此操作将永久删除该操作日志, 是否继续?',
      '警告',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
      }
    )

    await logApi.delete(id)
    ElMessage.success('删除成功')
    getList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
      ElMessage.error('删除失败：' + (error as Error).message || '未知错误')
    }
  }
}

// 批量删除
async function batchDelete() {
  if (selectedRows.value.length === 0) {
    ElMessage.warning('请选择要删除的日志')
    return
  }

  try {
    await ElMessageBox.confirm(
      `此操作将永久删除选中的 ${selectedRows.value.length} 条操作日志, 是否继续?`,
      '警告',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
      }
    )

    const ids = selectedRows.value.map(item => item.id)
    await logApi.batchDelete(ids)
    ElMessage.success('批量删除成功')
    selectedRows.value = []
    getList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('批量删除失败:', error)
      ElMessage.error('批量删除失败：' + (error as Error).message || '未知错误')
    }
  }
}

// 清空所有日志
async function clearAll() {
  try {
    await ElMessageBox.confirm(
      '此操作将清空所有操作日志, 此操作不可逆, 是否继续?',
      '警告',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
      }
    )

    await logApi.clearAll()
    ElMessage.success('清空成功')
    getList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('清空失败:', error)
      ElMessage.error('清空失败：' + (error as Error).message || '未知错误')
    }
  }
}

// 导出日志
async function exportLogs() {
  try {
    listLoading.value = true
    const response = await logApi.exportLogs(queryForm)

    // 创建下载链接
    const blob = new Blob([response.data], { type: 'application/vnd.ms-excel' })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `操作日志_${new Date().toLocaleDateString().replace(/\//g, '-')}.xlsx`
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    window.URL.revokeObjectURL(url)

    ElMessage.success('导出成功')
  } catch (error) {
    console.error('导出失败:', error)
    ElMessage.error('导出失败：' + (error as Error).message || '未知错误')
  } finally {
    listLoading.value = false
  }
}

// 表格选择变化
function handleSelectionChange(selection: OperationLog[]) {
  selectedRows.value = selection
}

// 分页大小变化
function handleSizeChange(size: number) {
  queryForm.pagesize = size
  queryForm.pagenum = 1
  getList()
}

// 当前页码变化
function handleCurrentChange(page: number) {
  queryForm.pagenum = page
  getList()
}

// 获取操作类型显示文本
function getOperationTypeText(type: string) {
  const typeMap: Record<string, string> = {
    'create': '新增',
    'ADD': '新增',
    'update': '修改',
    'UPDATE': '修改',
    'delete': '删除',
    'DELETE': '删除',
    'BATCH_DELETE': '批量删除',
    'select': '查询',
    'SELECT': '查询',
    'LOGIN': '登录',
    'LOGOUT': '登出',
    'UPLOAD': '上传'
  }
  return typeMap[type] || type
}

// 获取操作类型标签样式
function getOperationTypeTag(type: string) {
  const tagMap: Record<string, string> = {
    'create': 'success',
    'ADD': 'success',
    'update': 'warning',
    'UPDATE': 'warning',
    'delete': 'danger',
    'DELETE': 'danger',
    'BATCH_DELETE': 'danger',
    'select': 'info',
    'SELECT': 'info',
    'LOGIN': 'primary',
    'LOGOUT': 'primary',
    'UPLOAD': 'primary'
  }
  return tagMap[type] || ''
}

// 获取模块显示文本
function getModuleText(module: string) {
  const moduleMap: Record<string, string> = {
    'user': '用户管理',
    'organization': '组织管理',
    'system': '系统设置',
    'permission': '权限管理',
    'statistics': '数据统计'
  }
  return moduleMap[module] || module
}

// 组件挂载时获取数据
onMounted(() => {
  getList()
})
</script>

<style lang="less" scoped>
.admin-log {
  padding: 20px;

  .el-form {
    margin-bottom: 20px;

    .el-form-item {
      margin-right: 20px;
      margin-bottom: 10px;

      // 对于筛选项，适当调整宽度
      .el-select {
        min-width: 120px;
      }
    }

    // 确保表单行可以换行
    &::after {
      content: "";
      display: table;
      clear: both;
    }
  }

  .el-table {
    margin-bottom: 20px;
  }

  .el-pagination {
    margin-top: 20px;
  }
}
</style>
