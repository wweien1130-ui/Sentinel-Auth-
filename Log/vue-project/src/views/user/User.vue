<template>
  <div class="user-container">
    <div class="user-header">
      <h2>用户管理</h2>
      <p>管理系统用户信息</p>
    </div>

    <div class="user-content">
      <!-- 搜索表单 -->
      <el-form :inline="true" :model="queryForm" class="search-form">
        <el-form-item label="用户名">
          <el-input
            v-model="queryForm.username"
            placeholder="请输入用户名"
            clearable
            style="width: 200px"
          />
        </el-form-item>

        <el-form-item label="姓名">
          <el-input
            v-model="queryForm.name"
            placeholder="请输入姓名"
            clearable
            style="width: 200px"
          />
        </el-form-item>

        <el-form-item label="电话">
          <el-input
            v-model="queryForm.tel"
            placeholder="请输入电话"
            clearable
            style="width: 200px"
          />
        </el-form-item>

        <el-form-item label="注册时间">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
            style="width: 240px"
          />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>
            查询
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon>
            重置
          </el-button>
          <el-button type="danger" @click="handleAdd" v-permission="'user:add'">
            <el-icon><Plus /></el-icon>
            新增
          </el-button>
          <el-button
            type="danger"
            @click="handleBatchDelete"
            :disabled="selectedRows.length === 0"
            v-permission="'user:batchDelete'"
          >
            <el-icon><Delete /></el-icon>
            批量删除
          </el-button>
        </el-form-item>
      </el-form>

      <!-- 用户列表表格 -->
      <el-table
        v-loading="listLoading"
        :data="tableData"
        border
        style="width: 100%"
        :header-cell-style="{ background: '#f5f7fa' }"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="55" />

        <el-table-column prop="username" label="用户名" align="center" header-align="center" />

        <el-table-column prop="name" label="姓名" align="center" header-align="center" />

        <el-table-column prop="sex" label="性别" align="center" header-align="center">
          <template #default="scope">
            <el-tag :type="scope.row.sex === '男' ? 'primary' : 'danger'">
              {{ scope.row.sex }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="tel" label="电话" align="center" header-align="center" />

        <el-table-column label="头像" align="center" header-align="center">
          <template #default="scope">
            <el-image
              v-if="scope.row.headurl"
              :src="scope.row.headurl"
              :preview-src-list="[scope.row.headurl]"
              style="width: 50px; height: 50px; border-radius: 50%; object-fit: cover"
              fit="cover"
              :preview-teleported="true"
            >
              <template #error>
                <div
                  style="
                    display: flex;
                    align-items: center;
                    justify-content: center;
                    width: 50px;
                    height: 50px;
                    background: #f5f7fa;
                    border-radius: 50%;
                  "
                >
                  <el-icon><Picture /></el-icon>
                </div>
              </template>
            </el-image>
            <span v-else style="color: #999">暂无头像</span>
          </template>
        </el-table-column>

        <el-table-column label="操作" align="center" header-align="center" width="200">
          <template #default="scope">
            <el-button type="primary" size="small" @click="handleEdit(scope.row)" v-permission="'user:edit'">
              编辑
            </el-button>
            <el-button type="danger" size="small" @click="handleDelete(scope.row.id)" v-permission="'user:delete'">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-container">
        <el-pagination
          :current-page="queryForm.pageNum"
          :page-size="queryForm.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </div>

    <!-- 新增/编辑对话框 -->
    <UserDialog
      ref="userDialogRef"
      @operation-completed="loadData"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus, Delete, Picture } from '@element-plus/icons-vue'
import { userApi } from '@/api/user-api'
import UserDialog from './UserDialog.vue'
import Constants from '@/utils/constants'

// 定义用户类型
interface User {
  id: number
  username: string
  userpwd: string
  name: string
  sex: string
  tel: string
  headurl: string
}

// 列表数据
const tableData = ref<User[]>([])
// 加载状态
const listLoading = ref(false)
// 总条数
const total = ref(0)
// 选中的行
const selectedRows = ref<User[]>([])
// 对话框引用
const userDialogRef = ref<InstanceType<typeof UserDialog>>()
// 日期范围
const dateRange = ref<[string, string] | null>(null)

// 查询表单
const queryForm = reactive({
  username: '',
  name: '',
  tel: '',
  pageNum: 1,
  pageSize: Constants.PAGE_SIZE
})

// 加载数据
const loadData = async () => {
  try {
    listLoading.value = true
    const params = {
      username: queryForm.username.trim(),
      name: queryForm.name.trim(),
      tel: queryForm.tel.trim()
    }

    // 处理日期范围
    if (dateRange.value && dateRange.value.length === 2) {
      (params as any).dateRange = dateRange.value
    }

    const response = await userApi.queryPageList(params, queryForm.pageNum, queryForm.pageSize)

    // 处理后端返回的数据结构 R<PageInfo<List<Admin>>>
    // response.data 是 R 对象的 data 字段，里面包含 PageInfo
    if (response.data) {
      tableData.value = response.data.list || []
      total.value = Number(response.data.total) || 0
      console.log('Response:', response)
      console.log('Table data:', response.data.list)
    } else {
      tableData.value = []
      total.value = 0
    }
  } catch (error) {
    ElMessage.error('加载用户列表失败')
    console.error(error)
  } finally {
    listLoading.value = false
  }
}

// 搜索
const handleSearch = () => {
  queryForm.pageNum = 1
  loadData()
}

// 重置
const handleReset = () => {
  queryForm.username = ''
  queryForm.name = ''
  queryForm.tel = ''
  dateRange.value = null
  queryForm.pageNum = 1
  loadData()
}

// 新增
const handleAdd = () => {
  userDialogRef.value?.openDialog()
}

// 编辑
const handleEdit = (row: User) => {
  userDialogRef.value?.openDialog(row)
}

// 删除
const handleDelete = (id: number) => {
  ElMessageBox.confirm('确定要删除该用户吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await userApi.delete(id)
      ElMessage.success('删除成功')
      loadData()
    } catch (error) {
      ElMessage.error('删除失败')
      console.error(error)
    }
  }).catch(() => {})
}

// 批量删除
const handleBatchDelete = () => {
  ElMessageBox.confirm(`确定要删除选中的 ${selectedRows.value.length} 个用户吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const ids = selectedRows.value.map(item => item.id)
      await userApi.batchDelete(ids)
      ElMessage.success('批量删除成功')
      loadData()
    } catch (error) {
      ElMessage.error('批量删除失败')
      console.error(error)
    }
  }).catch(() => {})
}

// 表格选择变化
const handleSelectionChange = (selection: User[]) => {
  selectedRows.value = selection
}

// 页码变化
const handleCurrentChange = (page: number) => {
  console.log('页码变化:', page)
  queryForm.pageNum = page
  console.log('当前页码:', queryForm.pageNum)
  loadData()
}

// 每页大小变化
const handleSizeChange = (size: number) => {
  console.log('每页大小变化:', size)
  queryForm.pageSize = size
  queryForm.pageNum = 1
  console.log('新的页码:', queryForm.pageNum, '新的页大小:', queryForm.pageSize)
  loadData()
}

// 初始化加载
onMounted(() => {
  loadData()
})
</script>

<style scoped>
.user-container {
  padding: 20px;
}

.user-header {
  margin-bottom: 20px;
}

.user-header h2 {
  margin: 0 0 10px 0;
  font-size: 24px;
  color: #303133;
}

.user-header p {
  margin: 0;
  color: #909399;
  font-size: 14px;
}

.user-content {
  background: #fff;
  padding: 20px;
  border-radius: 4px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.search-form {
  margin-bottom: 20px;
}

.pagination-container {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}
</style>
