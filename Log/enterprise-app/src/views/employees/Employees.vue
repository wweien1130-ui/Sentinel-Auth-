<template>
  <div class="employees">
    <el-card class="employees-card">
      <template #header>
        <div class="card-header">
          <span>员工管理</span>
          <el-button type="primary" @click="openAddEmployeeDialog">添加员工</el-button>
        </div>
      </template>
      <div class="employees-content">
        <el-form :inline="true" class="search-form">
          <el-form-item label="员工姓名">
            <el-input v-model="searchForm.name" placeholder="请输入员工姓名" />
          </el-form-item>
          <el-form-item label="部门">
            <el-select v-model="searchForm.departmentId" placeholder="请选择部门">
              <el-option label="全部" value="" />
              <el-option v-for="dept in departments" :key="dept.id" :label="dept.name" :value="dept.id" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="search">查询</el-button>
            <el-button @click="reset">重置</el-button>
          </el-form-item>
        </el-form>

        <el-table :data="employees" style="width: 100%">
          <el-table-column prop="name" label="员工姓名" width="120" />
          <el-table-column prop="employeeId" label="员工编号" width="120" />
          <el-table-column prop="departmentName" label="所属部门" width="150" />
          <el-table-column prop="positionName" label="职位" width="120" />
          <el-table-column prop="phone" label="联系电话" width="150" />
          <el-table-column prop="email" label="邮箱" />
          <el-table-column prop="status" label="状态" width="100">
            <template #default="scope">
              <el-tag :type="scope.row.status ? 'success' : 'danger'">
                {{ scope.row.status ? '在职' : '离职' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="180" fixed="right">
            <template #default="scope">
              <el-button size="small" @click="openEditEmployeeDialog(scope.row)">编辑</el-button>
              <el-button size="small" @click="viewEmployeeDetail(scope.row)">详情</el-button>
              <el-button size="small" type="danger" @click="deleteEmployee(scope.row.id)">删除</el-button>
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

    <!-- 添加/编辑员工对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogType === 'add' ? '添加员工' : '编辑员工'"
      width="600px"
    >
      <el-form :model="employeeForm" :rules="rules" ref="employeeFormRef" label-width="120px">
        <el-form-item label="员工姓名" prop="name">
          <el-input v-model="employeeForm.name" placeholder="请输入员工姓名" />
        </el-form-item>
        <el-form-item label="员工编号" prop="employeeId">
          <el-input v-model="employeeForm.employeeId" placeholder="请输入员工编号" />
        </el-form-item>
        <el-form-item label="所属部门" prop="departmentId">
          <el-select v-model="employeeForm.departmentId" placeholder="请选择所属部门">
            <el-option v-for="dept in departments" :key="dept.id" :label="dept.name" :value="dept.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="职位" prop="positionId">
          <el-select v-model="employeeForm.positionId" placeholder="请选择职位">
            <el-option v-for="pos in positions" :key="pos.id" :label="pos.name" :value="pos.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="联系电话" prop="phone">
          <el-input v-model="employeeForm.phone" placeholder="请输入联系电话" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="employeeForm.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="入职日期" prop="hireDate">
          <el-date-picker
            v-model="employeeForm.hireDate"
            type="date"
            placeholder="请选择入职日期"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="employeeForm.status" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="saveEmployee">保存</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getEmployeeList, addEmployee, updateEmployee, deleteEmployee, getEmployeeById, getAllPositions } from '@/api/employee-api'
import { getAllDepartments } from '@/api/department-api'

const employees = ref([])

const departments = ref<any[]>([])
const positions = ref<any[]>([])

const searchForm = ref({
  name: '',
  departmentId: ''
})

const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const dialogVisible = ref(false)
const dialogType = ref('add')
const employeeFormRef = ref()
const employeeForm = ref({
  id: 0,
  name: '',
  employeeId: '',
  departmentId: '',
  positionId: '',
  phone: '',
  email: '',
  hireDate: '',
  status: true
})

const rules = {
  name: [{ required: true, message: '请输入员工姓名', trigger: 'blur' }],
  employeeId: [{ required: true, message: '请输入员工编号', trigger: 'blur' }],
  departmentId: [{ required: true, message: '请选择所属部门', trigger: 'blur' }],
  positionId: [{ required: true, message: '请选择职位', trigger: 'blur' }],
  phone: [{ required: true, message: '请输入联系电话', trigger: 'blur' }],
  email: [{ required: true, message: '请输入邮箱', trigger: 'blur' }],
  hireDate: [{ required: true, message: '请选择入职日期', trigger: 'blur' }]
}

const loadEmployees = async () => {
  try {
    const params = {
      name: searchForm.value.name,
      departmentId: searchForm.value.departmentId
    }
    const res = await getEmployeeList(params, currentPage.value, pageSize.value)
    if (res.code === 200 && res.data) {
      employees.value = (res.data.list || []).map((emp: any) => ({
        id: emp.id,
        name: emp.name,
        employeeId: emp.username,
        departmentId: emp.departmentId,
        departmentName: emp.departmentName || (emp.departmentId ? getDepartmentName(emp.departmentId) : ''),
        positionId: emp.positionId,
        positionName: emp.positionName || (emp.positionId ? getPositionName(emp.positionId) : ''),
        phone: emp.tel,
        email: emp.email,
        hireDate: emp.startTime,
        status: emp.status === 1
      }))
      total.value = res.data.total || 0
    }
  } catch (error) {
    console.error('加载员工列表失败:', error)
    ElMessage.error('加载员工列表失败')
  }
}

const getDepartmentName = (departmentId: number) => {
  const dept = departments.value.find((d: any) => d.id === departmentId)
  return dept ? dept.name : '-'
}

const getPositionName = (positionId: number) => {
  const pos = positions.value.find((p: any) => p.id === positionId)
  return pos ? pos.name : '-'
}

const loadDepartments = async () => {
  try {
    const res = await getAllDepartments()
    if (res.code === 200 && res.data) {
      departments.value = res.data || []
    }
  } catch (error) {
    console.error('加载部门列表失败:', error)
  }
}

const loadPositions = async () => {
  try {
    const res = await getAllPositions()
    if (res.code === 200 && res.data) {
      positions.value = res.data || []
    }
  } catch (error) {
    console.error('加载职位列表失败:', error)
  }
}

const search = () => {
  currentPage.value = 1
  loadEmployees()
}

const reset = () => {
  searchForm.value = {
    name: '',
    departmentId: ''
  }
  search()
}

const handleSizeChange = (size: number) => {
  pageSize.value = size
  loadEmployees()
}

const handleCurrentChange = (current: number) => {
  currentPage.value = current
  loadEmployees()
}

const openAddEmployeeDialog = () => {
  dialogType.value = 'add'
  employeeForm.value = {
    id: 0,
    name: '',
    employeeId: '',
    departmentId: '',
    positionId: '',
    phone: '',
    email: '',
    hireDate: '',
    status: true
  }
  dialogVisible.value = true
}

const openEditEmployeeDialog = (row: any) => {
  dialogType.value = 'edit'
  employeeForm.value = { ...row }
  dialogVisible.value = true
}

const viewEmployeeDetail = (row: any) => {
  ElMessage.success('查看员工详情: ' + row.name)
}

const saveEmployee = async () => {
  if (!employeeFormRef.value) return
  
  await employeeFormRef.value.validate(async (valid: boolean) => {
    if (valid) {
      try {
        if (dialogType.value === 'add') {
          const response = await addEmployee(employeeForm.value)
          if (response.code === 200) {
            ElMessage.success('添加成功')
            dialogVisible.value = false
            loadEmployees()
          } else {
            ElMessage.error('添加失败，请重试')
          }
        } else {
          const response = await updateEmployee(employeeForm.value)
          if (response.code === 200) {
            ElMessage.success('更新成功')
            dialogVisible.value = false
            loadEmployees()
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

const deleteEmployee = (id: number) => {
  ElMessageBox.confirm('确定要删除这个员工吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const response = await deleteEmployee(id)
      if (response.code === 200) {
        ElMessage.success('删除成功')
        loadEmployees()
      } else {
        ElMessage.error('删除失败，请重试')
      }
    } catch (error) {
      ElMessage.error('删除失败，请重试')
    }
  }).catch(() => {})
}

onMounted(() => {
  loadEmployees()
  loadDepartments()
  loadPositions()
})
</script>

<style lang="less" scoped>
.employees {
  .employees-card {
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