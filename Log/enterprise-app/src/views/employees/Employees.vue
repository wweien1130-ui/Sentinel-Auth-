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
          <el-table-column prop="position" label="职位" width="120" />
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
          <el-select v-model="employeeForm.departmentId" placeholder="请选择部门">
            <el-option v-for="dept in departments" :key="dept.id" :label="dept.name" :value="dept.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="职位" prop="position">
          <el-input v-model="employeeForm.position" placeholder="请输入职位" />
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
import { ElMessage } from 'element-plus'

const employees = ref([
  {
    id: 1,
    name: '张三',
    employeeId: 'EMP001',
    departmentId: 1,
    departmentName: '技术部',
    position: '前端开发',
    phone: '13800138001',
    email: 'zhangsan@example.com',
    hireDate: '2023-01-01',
    status: true
  },
  {
    id: 2,
    name: '李四',
    employeeId: 'EMP002',
    departmentId: 1,
    departmentName: '技术部',
    position: '后端开发',
    phone: '13800138002',
    email: 'lisi@example.com',
    hireDate: '2023-02-01',
    status: true
  },
  {
    id: 3,
    name: '王五',
    employeeId: 'EMP003',
    departmentId: 2,
    departmentName: '人力资源部',
    position: 'HR专员',
    phone: '13800138003',
    email: 'wangwu@example.com',
    hireDate: '2023-03-01',
    status: true
  }
])

const departments = ref([
  { id: 1, name: '技术部' },
  { id: 2, name: '人力资源部' },
  { id: 3, name: '财务部' },
  { id: 4, name: '市场部' }
])

const searchForm = ref({
  name: '',
  departmentId: ''
})

const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(3)

const dialogVisible = ref(false)
const dialogType = ref('add')
const employeeFormRef = ref()
const employeeForm = ref({
  id: 0,
  name: '',
  employeeId: '',
  departmentId: '',
  position: '',
  phone: '',
  email: '',
  hireDate: '',
  status: true
})

const rules = {
  name: [{ required: true, message: '请输入员工姓名', trigger: 'blur' }],
  employeeId: [{ required: true, message: '请输入员工编号', trigger: 'blur' }],
  departmentId: [{ required: true, message: '请选择所属部门', trigger: 'blur' }],
  position: [{ required: true, message: '请输入职位', trigger: 'blur' }],
  phone: [{ required: true, message: '请输入联系电话', trigger: 'blur' }],
  email: [{ required: true, message: '请输入邮箱', trigger: 'blur' }],
  hireDate: [{ required: true, message: '请选择入职日期', trigger: 'blur' }]
}

const search = () => {
  // 调用搜索API
  // const response = await searchEmployees(searchForm.value)
  // if (response.code === 200) {
  //   employees.value = response.data.list
  //   total.value = response.data.total
  // }
  ElMessage.success('搜索成功')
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
  // 重新加载数据
  // loadEmployees()
}

const handleCurrentChange = (current: number) => {
  currentPage.value = current
  // 重新加载数据
  // loadEmployees()
}

const openAddEmployeeDialog = () => {
  dialogType.value = 'add'
  employeeForm.value = {
    id: 0,
    name: '',
    employeeId: '',
    departmentId: '',
    position: '',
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
  // 跳转到员工详情页
  // router.push(`/home/employee-detail/${row.id}`)
  ElMessage.success('查看员工详情')
}

const saveEmployee = async () => {
  if (!employeeFormRef.value) return
  
  await employeeFormRef.value.validate(async (valid: boolean) => {
    if (valid) {
      try {
        if (dialogType.value === 'add') {
          // 调用添加员工API
          // const response = await addEmployee(employeeForm.value)
          // if (response.code === 200) {
            const newEmployee = { ...employeeForm.value, id: Date.now(), departmentName: departments.value.find(d => d.id === employeeForm.value.departmentId)?.name }
            employees.value.push(newEmployee)
            total.value++
            ElMessage.success('添加成功')
          // } else {
          //   ElMessage.error('添加失败，请重试')
          // }
        } else {
          // 调用更新员工API
          // const response = await updateEmployee(employeeForm.value)
          // if (response.code === 200) {
            const index = employees.value.findIndex(e => e.id === employeeForm.value.id)
            if (index !== -1) {
              employees.value[index] = { ...employeeForm.value, departmentName: departments.value.find(d => d.id === employeeForm.value.departmentId)?.name }
            }
            ElMessage.success('更新成功')
          // } else {
          //   ElMessage.error('更新失败，请重试')
          // }
        }
        dialogVisible.value = false
      } catch (error) {
        ElMessage.error('操作失败，请重试')
      }
    }
  })
}

const deleteEmployee = (id: number) => {
  // 调用删除员工API
  // const response = await deleteEmployee(id)
  // if (response.code === 200) {
    employees.value = employees.value.filter(e => e.id !== id)
    total.value--
    ElMessage.success('删除成功')
  // } else {
  //   ElMessage.error('删除失败，请重试')
  // }
}

onMounted(() => {
  // 加载员工列表
  // loadEmployees()
  // 加载部门列表
  // loadDepartments()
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
