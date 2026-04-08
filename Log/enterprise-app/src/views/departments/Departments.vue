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
          <el-table-column prop="parentName" label="上级部门" width="150" />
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
        <el-form-item label="上级部门" prop="parentId">
          <el-select v-model="departmentForm.parentId" placeholder="请选择上级部门">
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
import { ElMessage } from 'element-plus'

const departments = ref([
  {
    id: 1,
    name: '技术部',
    code: 'TECH',
    description: '负责公司技术开发工作',
    parentId: 0,
    parentName: '无',
    employeeCount: 10,
    status: true
  },
  {
    id: 2,
    name: '人力资源部',
    code: 'HR',
    description: '负责公司人力资源管理工作',
    parentId: 0,
    parentName: '无',
    employeeCount: 5,
    status: true
  },
  {
    id: 3,
    name: '财务部',
    code: 'FIN',
    description: '负责公司财务管理工作',
    parentId: 0,
    parentName: '无',
    employeeCount: 3,
    status: true
  },
  {
    id: 4,
    name: '市场部',
    code: 'MARKET',
    description: '负责公司市场营销工作',
    parentId: 0,
    parentName: '无',
    employeeCount: 8,
    status: true
  }
])

const allDepartments = ref([
  { id: 1, name: '技术部' },
  { id: 2, name: '人力资源部' },
  { id: 3, name: '财务部' },
  { id: 4, name: '市场部' }
])

const searchForm = ref({
  name: ''
})

const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(4)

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

const search = () => {
  // 调用搜索API
  // const response = await searchDepartments(searchForm.value)
  // if (response.code === 200) {
  //   departments.value = response.data.list
  //   total.value = response.data.total
  // }
  ElMessage.success('搜索成功')
}

const reset = () => {
  searchForm.value = {
    name: ''
  }
  search()
}

const handleSizeChange = (size: number) => {
  pageSize.value = size
  // 重新加载数据
  // loadDepartments()
}

const handleCurrentChange = (current: number) => {
  currentPage.value = current
  // 重新加载数据
  // loadDepartments()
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
          // 调用添加部门API
          // const response = await addDepartment(departmentForm.value)
          // if (response.code === 200) {
            const newDepartment = { ...departmentForm.value, id: Date.now(), parentName: departmentForm.value.parentId === 0 ? '无' : allDepartments.value.find(d => d.id === departmentForm.value.parentId)?.name, employeeCount: 0 }
            departments.value.push(newDepartment)
            allDepartments.value.push(newDepartment)
            total.value++
            ElMessage.success('添加成功')
          // } else {
          //   ElMessage.error('添加失败，请重试')
          // }
        } else {
          // 调用更新部门API
          // const response = await updateDepartment(departmentForm.value)
          // if (response.code === 200) {
            const index = departments.value.findIndex(d => d.id === departmentForm.value.id)
            if (index !== -1) {
              departments.value[index] = { ...departmentForm.value, parentName: departmentForm.value.parentId === 0 ? '无' : allDepartments.value.find(d => d.id === departmentForm.value.parentId)?.name }
            }
            const allIndex = allDepartments.value.findIndex(d => d.id === departmentForm.value.id)
            if (allIndex !== -1) {
              allDepartments.value[allIndex] = { ...departmentForm.value }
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

const deleteDepartment = (id: number) => {
  // 调用删除部门API
  // const response = await deleteDepartment(id)
  // if (response.code === 200) {
    departments.value = departments.value.filter(d => d.id !== id)
    allDepartments.value = allDepartments.value.filter(d => d.id !== id)
    total.value--
    ElMessage.success('删除成功')
  // } else {
  //   ElMessage.error('删除失败，请重试')
  // }
}

onMounted(() => {
  // 加载部门列表
  // loadDepartments()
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
