<template>
  <div class="departments">
    <el-card class="departments-card">
      <template #header>
        <div class="card-header">
          <span>部门管理</span>
          <el-button type="primary" @click="openAddDepartmentDialog">添加部门</el-button>
        </div>
      </template>
      <div class="departments-content">
        <el-form :inline="true" class="search-form">
          <el-form-item label="部门名称">
            <el-input v-model="searchForm.name" placeholder="请输入部门名称" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="search">查询</el-button>
            <el-button @click="reset">重置</el-button>
          </el-form-item>
        </el-form>

        <el-table :data="departments" style="width: 100%">
          <el-table-column prop="name" label="部门名称" width="180" />
          <el-table-column prop="code" label="部门编码" width="120" />
          <el-table-column prop="description" label="部门描述" />
          <el-table-column prop="orgName" label="上级组织" width="150" />
          <el-table-column prop="employeeCount" label="员工数量" width="100" />
          <el-table-column prop="status" label="状态" width="100">
            <template #default="scope">
              <el-tag :type="scope.row.status ? 'success' : 'danger'">
                {{ scope.row.status ? '启用' : '禁用' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="150" fixed="right">
            <template #default="scope">
              <el-button size="small" @click="openEditDepartmentDialog(scope.row)">编辑</el-button>
              <el-button size="small" type="danger" @click="deleteDepartment(scope.row.id)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>

        <div class="pagination">
          <el-pagination
            v-model:current-page="currentPage"
            v-model:page-size="pageSize"
            :page-sizes="[10, 20, 50, 100]"
            layout="total, sizes, prev, pager, next, jumper"
            :total="total"
            @size-change="handleSizeChange"
            @current-change="handleCurrentChange"
          />
        </div>
      </div>
    </el-card>

    <!-- 添加/编辑部门对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogType === 'add' ? '添加部门' : '编辑部门'"
      width="500px"
    >
      <el-form :model="departmentForm" :rules="rules" ref="departmentFormRef" label-width="120px">
        <el-form-item label="部门名称" prop="name">
          <el-input v-model="departmentForm.name" placeholder="请输入部门名称" />
        </el-form-item>
        <el-form-item label="部门编码" prop="code">
          <el-input v-model="departmentForm.code" placeholder="请输入部门编码" />
        </el-form-item>
        <el-form-item label="部门描述" prop="description">
          <el-input v-model="departmentForm.description" type="textarea" placeholder="请输入部门描述" />
        </el-form-item>
        <el-form-item label="上级组织" prop="parentId">
          <el-select v-model="departmentForm.parentId" placeholder="请选择上级组织">
            <el-option label="无" value="0" />
            <el-option v-for="dept in allDepartments" :key="dept.id" :label="dept.name" :value="dept.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="departmentForm.status" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="saveDepartment">保存</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getDepartmentList, getAllDepartments, addDepartment, updateDepartment, deleteDepartment } from '@/api/department-api'
import { getDepartmentDistribution } from '@/api/dashboard-api'

const departments = ref<any[]>([])
const allDepartments = ref<any[]>([])
const departmentDistribution = ref<any[]>([])

const searchForm = ref({
  name: ''
})

const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const dialogVisible = ref(false)
const dialogType = ref('add')
const departmentFormRef = ref()
const departmentForm = ref({
  id: 0,
  name: '',
  code: '',
  description: '',
  parentId: 0,
  status: true
})

const rules = {
  name: [{ required: true, message: '请输入部门名称', trigger: 'blur' }],
  code: [{ required: true, message: '请输入部门编码', trigger: 'blur' }]
}

const loadDepartmentDistribution = async () => {
  try {
    const res = await getDepartmentDistribution()
    if (res.code === 200 && res.data) {
      departmentDistribution.value = res.data || []
    }
  } catch (error) {
    console.error('加载部门人员分布失败:', error)
  }
}

const loadDepartments = async () => {
  try {
    await loadDepartmentDistribution()
    
    const params = {
      name: searchForm.value.name
    }
    const res = await getDepartmentList(params, currentPage.value, pageSize.value)
    if (res.code === 200 && res.data) {
      const distMap = new Map(departmentDistribution.value.map((d: any) => [d.name, d.value]))
      departments.value = (res.data.list || []).map((dept: any) => ({
        id: dept.id,
        name: dept.name,
        code: dept.code,
        description: dept.description || dept.remark,
        parentId: dept.parentId,
        orgName: dept.orgName || '-',
        status: dept.status === 1,
        employeeCount: distMap.get(dept.name) || 0,
        parentName: dept.parentName || ''
      }))
      total.value = res.data.total || 0
    }
  } catch (error) {
    console.error('加载部门列表失败:', error)
    ElMessage.error('加载部门列表失败')
  }
}

const loadAllDepartments = async () => {
  try {
    const res = await getAllDepartments()
    if (res.code === 200 && res.data) {
      allDepartments.value = (res.data || []).map((dept: any) => ({
        id: dept.id,
        name: dept.name,
        code: dept.code,
        description: dept.description || dept.remark,
        parentId: dept.parentId,
        status: dept.status === 1
      }))
    }
  } catch (error) {
    console.error('加载全部部门失败:', error)
  }
}

const search = () => {
  currentPage.value = 1
  loadDepartments()
}

const reset = () => {
  searchForm.value = {
    name: ''
  }
  search()
}

const handleSizeChange = (size: number) => {
  pageSize.value = size
  loadDepartments()
}

const handleCurrentChange = (current: number) => {
  currentPage.value = current
  loadDepartments()
}

const openAddDepartmentDialog = () => {
  dialogType.value = 'add'
  departmentForm.value = {
    id: 0,
    name: '',
    code: '',
    description: '',
    parentId: 0,
    status: true
  }
  dialogVisible.value = true
}

const openEditDepartmentDialog = (row: any) => {
  dialogType.value = 'edit'
  departmentForm.value = { ...row }
  dialogVisible.value = true
}

const saveDepartment = async () => {
  if (!departmentFormRef.value) return
  
  await departmentFormRef.value.validate(async (valid: boolean) => {
    if (valid) {
      try {
        if (dialogType.value === 'add') {
          const response = await addDepartment(departmentForm.value)
          if (response.code === 200) {
            ElMessage.success('添加成功')
            dialogVisible.value = false
            loadDepartments()
            loadAllDepartments()
          } else {
            ElMessage.error('添加失败，请重试')
          }
        } else {
          const response = await updateDepartment(departmentForm.value)
          if (response.code === 200) {
            ElMessage.success('更新成功')
            dialogVisible.value = false
            loadDepartments()
            loadAllDepartments()
          } else {
            ElMessage.error('更新失败，请重试')
          }
        }
      } catch (error) {
        ElMessage.error('操作失败，请重试')
      }
    }
  })
}

const deleteDepartment = (id: number) => {
  ElMessageBox.confirm('确定要删除这个部门吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const response = await deleteDepartment(id)
      if (response.code === 200) {
        ElMessage.success('删除成功')
        loadDepartments()
        loadAllDepartments()
      } else {
        ElMessage.error('删除失败，请重试')
      }
    } catch (error) {
      ElMessage.error('删除失败，请重试')
    }
  }).catch(() => {})
}

onMounted(() => {
  loadDepartments()
  loadAllDepartments()
})
</script>

<style lang="less" scoped>
.departments {
  .departments-card {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }

    .search-form {
      margin-bottom: 20px;
    }

    .pagination {
      margin-top: 20px;
      display: flex;
      justify-content: flex-end;
    }
  }
}
</style>