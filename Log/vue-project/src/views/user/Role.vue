<template>
  <div class="role-container">
    <div class="page-header">
      <h2>角色管理</h2>
      <p>管理系统角色和权限分配</p>
    </div>

    <div class="role-content">
      <!-- 搜索表单 -->
      <el-form :inline="true" :model="queryForm" class="search-form">
        <el-form-item label="角色名称">
          <el-input
            v-model="queryForm.roleName"
            placeholder="请输入角色名称"
            clearable
            style="width: 200px"
          />
        </el-form-item>

        <el-form-item label="角色状态">
          <el-select
            v-model="queryForm.status"
            placeholder="请选择状态"
            clearable
            style="width: 150px"
          >
            <el-option label="启用" value="1" />
            <el-option label="禁用" value="0" />
          </el-select>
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
          <el-button type="primary" @click="handleAdd" v-permission="'role:add'">
            <el-icon><Plus /></el-icon>
            新增角色
          </el-button>
        </el-form-item>
      </el-form>

      <!-- 角色列表表格 -->
      <el-table
        v-loading="listLoading"
        :data="tableData"
        border
        style="width: 100%"
        :header-cell-style="{ background: '#f5f7fa' }"
      >
        <el-table-column prop="id" label="ID" width="80" align="center" header-align="center" />

        <el-table-column prop="roleName" label="角色名称" align="center" header-align="center" />

        <el-table-column prop="roleCode" label="角色编码" align="center" header-align="center" />

        <el-table-column prop="description" label="描述" align="center" header-align="center" />

        <el-table-column label="状态" align="center" header-align="center">
          <template #default="scope">
            <el-tag :type="scope.row.status === 1 || scope.row.status === '1' ? 'success' : 'danger'">
              {{ scope.row.status === 1 || scope.row.status === '1' ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="createTime" label="创建时间" align="center" header-align="center" />

        <el-table-column label="操作" align="center" header-align="center" width="250">
          <template #default="scope">
            <el-button type="primary" size="small" @click="handleEdit(scope.row)" v-permission="'role:edit'">
              编辑
            </el-button>
            <el-button type="warning" size="small" @click="handlePermission(scope.row)" v-permission="'role:assignPermissions'">
              权限设置
            </el-button>
            <el-button type="danger" size="small" @click="handleDelete(scope.row)" v-permission="'role:delete'">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="queryForm.pageNum"
          v-model:page-size="queryForm.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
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
        :model="roleForm"
        :rules="roleRules"
        label-width="100px"
      >
        <el-form-item label="角色名称" prop="roleName">
          <el-input
            v-model="roleForm.roleName"
            placeholder="请输入角色名称"
          />
        </el-form-item>

        <el-form-item label="角色编码" prop="roleCode">
          <el-input
            v-model="roleForm.roleCode"
            placeholder="请输入角色编码（如：admin）"
            :disabled="isEditMode"
          />
        </el-form-item>

        <el-form-item label="描述" prop="description">
          <el-input
            v-model="roleForm.description"
            type="textarea"
            :rows="3"
            placeholder="请输入角色描述"
          />
        </el-form-item>

        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="roleForm.status">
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

    <!-- 权限设置对话框 -->
    <el-dialog
      v-model="permissionDialogVisible"
      title="权限设置"
      width="500px"
      :close-on-click-modal="false"
    >
      <div class="permission-dialog-content">
        <div class="role-info">
          <span class="label">当前角色：</span>
          <span class="value">{{ currentRole?.roleName }}</span>
        </div>

        <div class="permission-tree-container">
          <el-tree
            ref="permissionTreeRef"
            v-loading="permissionLoading"
            :data="permissionTree"
            :props="treeProps"
            show-checkbox
            node-key="id"
            :default-checked-keys="checkedPermissions"
            :default-expand-all="true"
            check-strictly
          />
        </div>
      </div>

      <template #footer>
        <div class="dialog-footer">
          <el-button @click="permissionDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handlePermissionSubmit" :loading="permissionLoading">
            保存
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
import Constants from '@/utils/constants'
import { roleApi } from '@/api/role-api'
import { permissionApi } from '@/api/permission-api'

// 定义角色类型
interface Role {
  id: number
  roleName: string
  roleCode: string
  description: string
  status: string
  createTime: string
}

// 列表数据


// const tableData = ref<Role[]>([])
// const tableData = ref<Role[]>([
//   { id: 1, roleName: '超级管理员', roleCode: 'super_admin', description: '拥有系统所有权限', status: '1', createTime: '2024-01-01 10:00:00' },
//   { id: 2, roleName: '管理员', roleCode: 'admin', description: '拥有系统管理权限', status: '1', createTime: '2024-01-02 10:00:00' },
//   { id: 3, roleName: '普通用户', roleCode: 'user', description: '普通用户权限', status: '1', createTime: '2024-01-03 10:00:00' },
//   { id: 4, roleName: '访客', roleCode: 'guest', description: '只读权限', status: '0', createTime: '2024-01-04 10:00:00' }
// ])

const tableData = ref<Role[]>([])
// 加载状态
const listLoading = ref(false)
// 总条数
const total = ref(0)
// 对话框显示状态
const dialogVisible = ref(false)
// 是否为编辑模式
const isEditMode = ref(false)
// 提交加载状态
const submitLoading = ref(false)
// 表单引用
const formRef = ref<FormInstance>()

// 权限设置相关变量
const permissionDialogVisible = ref(false)
const permissionLoading = ref(false)
const permissionTreeRef = ref()
const currentRole = ref<Role | null>(null)
const permissionTree = ref<any[]>([])
const checkedPermissions = ref<number[]>([])

// 树形组件配置
const treeProps = {
  children: 'children',
  label: 'name'
}

// 查询表单
const queryForm = reactive({
  roleName: '',
  status: '',
  pageNum: 1,
  pageSize: Constants.PAGE_SIZE
})

// 角色表单数据
const roleForm = reactive({
  id: null as number | null,
  roleName: '',
  roleCode: '',
  description: '',
  status: '1'
})

// 角色表单验证规则
const roleRules: FormRules = {
  roleName: [
    { required: true, message: '请输入角色名称', trigger: 'blur' }
  ],
  roleCode: [
    { required: true, message: '请输入角色编码', trigger: 'blur' },
    { pattern: /^[a-zA-Z_][a-zA-Z0-9_-]*$/, message: '角色编码只能包含字母、数字、下划线和横线，且不能以数字开头', trigger: 'blur' }
  ]
}

// 对话框标题
const dialogTitle = computed(() => {
  return isEditMode.value ? '编辑角色' : '新增角色'
})

// 加载数据
const loadData = async () => {
  try {
    listLoading.value = true

    const params = {
      roleName: queryForm.roleName.trim(),
      status: queryForm.status
    }

    const response = await roleApi.queryPageList(params, queryForm.pageNum, queryForm.pageSize)

    if (response.data) {
      tableData.value = response.data.list || []
      total.value = Number(response.data.total) || 0
    } else {
      tableData.value = []
      total.value = 0
    }
  } catch (error) {
    ElMessage.error('加载角色列表失败')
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
  queryForm.roleName = ''
  queryForm.status = ''
  queryForm.pageNum = 1
  loadData()
}

// 新增
const handleAdd = () => {
  isEditMode.value = false
  resetForm()
  dialogVisible.value = true
}

// 编辑
const handleEdit = (row: Role) => {
  isEditMode.value = true
  roleForm.id = row.id
  roleForm.roleName = row.roleName
  roleForm.roleCode = row.roleCode
  roleForm.description = row.description
  roleForm.status = row.status
  dialogVisible.value = true
}

// 权限设置
const handlePermission = async (row: Role) => {
  if (!row || !row.id) {
    ElMessage.error('角色信息不完整')
    return
  }

  currentRole.value = row
  permissionDialogVisible.value = true
  permissionLoading.value = true
  checkedPermissions.value = []

  try {
    // 获取权限树
    const treeResponse = await permissionApi.queryTreeList()
        console.log('权限树响应:', treeResponse)

    if (treeResponse.data) {
      permissionTree.value = treeResponse.data
            console.log('权限树数据:', permissionTree.value)

    } else {
      permissionTree.value = []
    }

    // 获取角色当前权限
    const permResponse = await roleApi.getRolePermissions(row.id)
        console.log('角色权限响应:', permResponse)

    if (permResponse.data && Array.isArray(permResponse.data)) {
      checkedPermissions.value = permResponse.data
      console.log('已勾选权限:', checkedPermissions.value)
    } else {
      checkedPermissions.value = []
    }
  } catch (error) {
    ElMessage.error('加载权限数据失败')
    console.error(error)
  } finally {
    permissionLoading.value = false
  }
}

// 保存权限设置
const handlePermissionSubmit = async () => {
  if (!currentRole.value || !currentRole.value.id) {
    ElMessage.error('角色信息不完整')
    return
  }

  const checkedNodes = permissionTreeRef.value?.getCheckedKeys() || []
  permissionLoading.value = true

  try {
    await roleApi.assignPermissions(currentRole.value.id, checkedNodes)
    ElMessage.success('权限保存成功')
    permissionDialogVisible.value = false
  } catch (error) {
    ElMessage.error('权限保存失败')
    console.error(error)
  } finally {
    permissionLoading.value = false
  }
}

// 删除
const handleDelete = async (row: Role) => {
  if (!row || !row.id) {
    ElMessage.error('角色信息不完整，无法删除')
    return
  }

  try {
    await ElMessageBox.confirm(`确定要删除角色"${row.roleName}"吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    await roleApi.delete(row.id)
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
    if (isEditMode.value && roleForm.id) {
      // 更新角色
      await roleApi.update(roleForm)
      ElMessage.success('修改成功')
    } else {
      // 新增角色
      await roleApi.add(roleForm)
      ElMessage.success('新增成功')
    }

    dialogVisible.value = false
    loadData()
  } catch (error) {
    ElMessage.error(isEditMode.value ? '修改失败' : '新增失败')
    console.error(error)
  } finally {
    submitLoading.value = false
  }
}

// 重置表单
const resetForm = () => {
  roleForm.id = null
  roleForm.roleName = ''
  roleForm.roleCode = ''
  roleForm.description = ''
  roleForm.status = '1'
  formRef.value?.clearValidate()
}

// 页码变化
const handleCurrentChange = (page: number) => {
  queryForm.pageNum = page
  loadData()
}

// 每页大小变化
const handleSizeChange = (size: number) => {
  queryForm.pageSize = size
  queryForm.pageNum = 1
  loadData()
}

// 初始化加载
onMounted(() => {
  loadData()
})
</script>

<style scoped>
.role-container {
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

.role-content {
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

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

.permission-dialog-content {
  max-height: 400px;
  overflow-y: auto;
}

.role-info {
  margin-bottom: 15px;
  padding: 10px;
  background: #f5f7fa;
  border-radius: 4px;
}

.role-info .label {
  font-weight: bold;
  color: #606266;
}

.role-info .value {
  color: #409eff;
  margin-left: 10px;
}

.permission-tree-container {
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  padding: 10px;
  max-height: 300px;
  overflow-y: auto;
}
</style>
