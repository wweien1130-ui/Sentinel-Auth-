<template>
  <div class="permission-manage-container">
    <div class="page-header">
      <h2>权限管理</h2>
      <p>管理系统所有权限的增删改查</p>
    </div>

    <div class="permission-content">
      <!-- 搜索表单 -->
      <el-form :inline="true" :model="queryForm" class="search-form">
        <el-form-item label="权限名称">
          <el-input
            v-model="queryForm.name"
            placeholder="请输入权限名称"
            clearable
            style="width: 200px"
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
          <el-button type="primary" @click="handleAdd" v-permission="'permission:add'">
            <el-icon><Plus /></el-icon>
            新增权限
          </el-button>
        </el-form-item>
      </el-form>

      <!-- 权限树表格 -->
      <el-table
        v-loading="listLoading"
        :data="permissionList"
        border
        style="width: 100%"
        :header-cell-style="{ background: '#f5f7fa' }"
      >
        <el-table-column prop="id" label="ID" width="80" align="center" header-align="center" />

        <el-table-column prop="name" label="权限名称" align="center" header-align="center" />

        <el-table-column prop="code" label="权限编码" align="center" header-align="center" />

        <el-table-column prop="type" label="类型" align="center" header-align="center" width="120">
          <template #default="scope">
            <el-tag :type="getTypeTag(scope.row.type)">
              {{ scope.row.type }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="parentId" label="父级ID" align="center" header-align="center" width="100" />

        <el-table-column prop="status" label="状态" align="center" header-align="center" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'">
              {{ scope.row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="createdAt" label="创建时间" align="center" header-align="center" width="180" />

        <el-table-column label="操作" align="center" header-align="center" width="200">
          <template #default="scope">
            <el-button type="primary" size="small" @click="handleEdit(scope.row)" v-permission="'permission:edit'">
              编辑
            </el-button>
            <el-button type="danger" size="small" @click="handleDelete(scope.row)" v-permission="'permission:delete'">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 新增/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="500px"
      :close-on-click-modal="false"
    >
      <el-form
        ref="formRef"
        :model="permissionForm"
        :rules="permissionRules"
        label-width="100px"
      >
        <el-form-item label="权限名称" prop="name">
          <el-input
            v-model="permissionForm.name"
            placeholder="请输入权限名称"
          />
        </el-form-item>

        <el-form-item label="权限编码" prop="code">
          <el-input
            v-model="permissionForm.code"
            placeholder="请输入权限编码（如：user_list）"
          />
        </el-form-item>

        <el-form-item label="权限类型" prop="type">
          <el-select
            v-model="permissionForm.type"
            placeholder="请选择权限类型"
          >
            <el-option label="MENU" value="MENU" />
            <el-option label="BUTTON" value="BUTTON" />
            <el-option label="API" value="API" />
          </el-select>
        </el-form-item>

        <el-form-item label="父级权限" prop="parentId">
          <el-select
            v-model="permissionForm.parentId"
            placeholder="请选择父级权限"
          >
            <el-option label="顶级权限" value="0" />
            <el-option
              v-for="permission in parentPermissionList"
              :key="permission.id"
              :label="permission.name"
              :value="permission.id"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="路径" prop="path">
          <el-input
            v-model="permissionForm.path"
            placeholder="请输入路径（如：/user/list）"
          />
        </el-form-item>

        <el-form-item label="组件" prop="component">
          <el-input
            v-model="permissionForm.component"
            placeholder="请输入组件路径"
          />
        </el-form-item>

        <el-form-item label="图标" prop="icon">
          <el-input
            v-model="permissionForm.icon"
            placeholder="请输入图标名称"
          />
        </el-form-item>

        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="permissionForm.status">
            <el-radio label="1">启用</el-radio>
            <el-radio label="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>

      <template #footer>
        <div class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit" :loading="submitLoading">
            确定
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { Search, Refresh, Plus } from '@element-plus/icons-vue'
import { permissionApi } from '@/api/permission-api'

// 定义权限类型
interface Permission {
  id: number
  name: string
  code: string
  type: string
  parentId: number
  level?: number
  path?: string
  component?: string
  icon?: string
  orderNum?: number
  status: number
  createdBy?: number
  updatedBy?: number
  createdAt: string
  updatedAt: string
  children?: Permission[]
}

// 列表数据
const permissionList = ref<Permission[]>([])
// 父级权限列表
const parentPermissionList = ref<Permission[]>([])
// 加载状态
const listLoading = ref(false)
// 对话框显示状态
const dialogVisible = ref(false)
// 提交加载状态
const submitLoading = ref(false)
// 表单引用
const formRef = ref<FormInstance>()

// 查询表单
const queryForm = reactive({
  name: ''
})

// 权限表单数据
const permissionForm = reactive({
  id: null as number | null,
  name: '',
  code: '',
  type: 'MENU',
  parentId: 0,
  path: '',
  component: '',
  icon: '',
  status: 1
})

// 权限表单验证规则
const permissionRules: FormRules = {
  name: [
    { required: true, message: '请输入权限名称', trigger: 'blur' }
  ],
  code: [
    { required: true, message: '请输入权限编码', trigger: 'blur' }
  ],
  type: [
    { required: true, message: '请选择权限类型', trigger: 'blur' }
  ]
}

// 对话框标题
const dialogTitle = computed(() => {
  return permissionForm.id ? '编辑权限' : '新增权限'
})

// 获取类型标签颜色
const getTypeTag = (type: string) => {
  switch (type) {
    case 'MENU': return 'success'
    case 'BUTTON': return 'primary'
    case 'API': return 'warning'
    default: return 'info'
  }
}

// 加载数据
const loadData = async () => {
  try {
    listLoading.value = true

    const response = await permissionApi.queryAllList()
    if (response.data) {
      permissionList.value = response.data
      // 过滤出顶级权限和一级权限作为父级选项
      parentPermissionList.value = response.data.filter((item: Permission) =>
        item.parentId === 0 || item.level === 1
      )
    } else {
      permissionList.value = []
      parentPermissionList.value = []
    }
  } catch (error) {
    ElMessage.error('加载权限列表失败')
    console.error(error)
  } finally {
    listLoading.value = false
  }
}

// 搜索
const handleSearch = () => {
  loadData()
}

// 重置
const handleReset = () => {
  queryForm.name = ''
  loadData()
}

// 新增
const handleAdd = () => {
  resetForm()
  dialogVisible.value = true
}

// 编辑
const handleEdit = (row: Permission) => {
  Object.assign(permissionForm, row)
  dialogVisible.value = true
}

// 删除
const handleDelete = async (row: Permission) => {
  if (!row || !row.id) {
    ElMessage.error('权限信息不完整，无法删除')
    return
  }

  try {
    await ElMessageBox.confirm(`确定要删除权限"${row.name}"吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    await permissionApi.delete(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
      console.error(error)
    }
  }
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return

  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  submitLoading.value = true
  try {
    if (permissionForm.id) {
      // 更新权限
      await permissionApi.update(permissionForm)
      ElMessage.success('修改成功')
    } else {
      // 新增权限
      await permissionApi.add(permissionForm)
      ElMessage.success('新增成功')
    }

    dialogVisible.value = false
    loadData()
  } catch (error) {
    ElMessage.error(permissionForm.id ? '修改失败' : '新增失败')
    console.error(error)
  } finally {
    submitLoading.value = false
  }
}

// 重置表单
const resetForm = () => {
  permissionForm.id = null
  permissionForm.name = ''
  permissionForm.code = ''
  permissionForm.type = 'MENU'
  permissionForm.parentId = 0
  permissionForm.path = ''
  permissionForm.component = ''
  permissionForm.icon = ''
  permissionForm.status = 1
  formRef.value?.clearValidate()
}

// 初始化加载
onMounted(() => {
  loadData()
})
</script>

<style scoped>
.permission-manage-container {
  padding: 20px;
}

.page-header {
  margin-bottom: 20px;
}

.page-header h2 {
  margin: 0 0 10px 0;
  font-size: 24px;
  color: #303133;
}

.page-header p {
  margin: 0;
  color: #909399;
  font-size: 14px;
}

.permission-content {
  background: #fff;
  padding: 20px;
  border-radius: 4px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.search-form {
  margin-bottom: 20px;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}
</style>
