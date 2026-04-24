<template>
  <div class="department-container">
    <div class="page-header">
      <h2>部门管理</h2>
      <p>管理企业各部门信息</p>
    </div>

    <div class="department-content">
      <!-- 搜索表单 -->
      <el-form :inline="true" :model="queryForm" class="search-form" @keyup.enter="handleSearch">
        <el-form-item label="所属组织">
          <el-select
            v-model="queryForm.orgId"
            placeholder="请选择组织"
            clearable
            style="width: 200px"
          >
            <el-option
              v-for="org in orgList"
              :key="org.id"
              :label="org.name"
              :value="org.id"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="部门名称">
          <el-input
            v-model="queryForm.name"
            placeholder="请输入部门名称"
            clearable
            style="width: 200px"
            @keyup.enter="handleSearch"
          />
        </el-form-item>

        <el-form-item label="负责人">
          <el-input
            v-model="queryForm.leader"
            placeholder="请输入负责人"
            clearable
            style="width: 150px"
            @keyup.enter="handleSearch"
          />
        </el-form-item>

        <el-form-item label="成立时间">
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
          <el-button type="primary" @click="handleAdd" v-permission="'dept:add'">
            <el-icon><Plus /></el-icon>
            新增
          </el-button>
          <el-button
            type="danger"
            @click="handleBatchDelete"
            :disabled="selectedRows.length === 0"
            v-permission="'dept:batchDelete'"
          >
            <el-icon><Delete /></el-icon>
            批量删除
          </el-button>
        </el-form-item>
      </el-form>

      <!-- 部门列表表格 -->
      <el-table
        v-loading="listLoading"
        :data="tableData"
        border
        style="width: 100%"
        :header-cell-style="{ background: '#f5f7fa' }"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="55" />

        <el-table-column prop="id" label="ID" width="80" align="center" header-align="center" />



        <el-table-column prop="name" label="部门名称" align="center" header-align="center" />

        <el-table-column prop="code" label="部门编码" align="center" header-align="center" />

        <el-table-column prop="orgName" label="所属组织" align="center" header-align="center" />


        <el-table-column prop="leader" label="组织负责人" align="center" header-align="center" />

        <el-table-column prop="tel" label="联系电话" align="center" header-align="center" />

        <el-table-column prop="email" label="邮箱" align="center" header-align="center" />

        <el-table-column label="状态" align="center" header-align="center">
          <template #default="scope">
            <el-tag :type="scope.row.status === '1' || scope.row.status === 1 ? 'success' : 'danger'">
              {{ scope.row.status === '1' || scope.row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="createTime" label="成立时间" align="center" header-align="center" />

        <el-table-column label="操作" align="center" header-align="center" width="200">
          <template #default="scope">
            <el-button type="primary" size="small" @click="handleEdit(scope.row)" v-permission="'dept:edit'">
              编辑
            </el-button>
            <el-button type="danger" size="small" @click="handleDelete(scope.row)" v-permission="'dept:delete'">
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
      width="600px"
      :close-on-click-modal="false"
    >
      <el-form
        ref="formRef"
        :model="deptForm"
        :rules="deptRules"
        label-width="100px"
      >
        <el-form-item label="所属组织" prop="orgId">
          <el-select
            v-model="deptForm.orgId"
            placeholder="请选择所属组织"
            style="width: 100%"
          >
            <el-option
              v-for="org in orgList"
              :key="org.id"
              :label="org.name"
              :value="org.id"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="上级部门" prop="parentId">
          <el-select
            v-model="deptForm.parentId"
            placeholder="请选择上级部门（顶级部门不选）"
            clearable
            style="width: 100%"
          >
            <el-option
              v-for="dept in deptList"
              :key="dept.id"
              :label="dept.name"
              :value="dept.id"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="部门名称" prop="name">
          <el-input
            v-model="deptForm.name"
            placeholder="请输入部门名称"
          />
        </el-form-item>

        <el-form-item label="部门编码" prop="code">
          <el-input
            v-model="deptForm.code"
            placeholder="请输入部门编码（如：TECH-DEPT）"
          />
        </el-form-item>

        <el-form-item label="部门负责人" prop="leader">
          <el-input
            v-model="deptForm.leader"
            placeholder="请输入负责人姓名"
          />
        </el-form-item>

        <el-form-item label="联系电话" prop="tel">
          <el-input
            v-model="deptForm.tel"
            placeholder="请输入联系电话"
          />
        </el-form-item>

        <el-form-item label="邮箱" prop="email">
          <el-input
            v-model="deptForm.email"
            placeholder="请输入邮箱地址"
          />
        </el-form-item>

        <el-form-item label="备注" prop="remark">
          <el-input
            v-model="deptForm.remark"
            type="textarea"
            :rows="2"
            placeholder="请输入备注信息"
          />
        </el-form-item>

        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="deptForm.status">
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
import { Search, Refresh, Plus, Delete } from '@element-plus/icons-vue'
import { departmentApi } from '@/api/department-api'
import { organizationApi } from '@/api/organization-api'
import Constants from '@/utils/constants'

// 定义部门类型
interface Department {
  id: number
  orgId: number
  orgName: string
  parentId: number | null
  name: string
  code: string
  leader: string
  tel: string
  email: string
  remark: string
  status: string
  createTime: string
}

// 列表数据
const tableData = ref<Department[]>([])
// 加载状态
const listLoading = ref(false)
// 总条数
const total = ref(0)
// 选中的行
const selectedRows = ref<Department[]>([])
// 对话框显示状态
const dialogVisible = ref(false)
// 是否为编辑模式
const isEditMode = ref(false)
// 提交加载状态
const submitLoading = ref(false)
// 表单引用
const formRef = ref<FormInstance>()
// 日期范围
const dateRange = ref<[string, string] | null>(null)
// 组织列表
const orgList = ref<any[]>([])
// 部门列表（用于上级部门选择）
const deptList = ref<any[]>([])

// 查询表单
const queryForm = reactive({
  orgId: null as number | null,
  name: '',
  leader: '',
  dateRange: null as [string, string] | null,
  pageNum: 1,
  pageSize: Constants.PAGE_SIZE
})

// 部门表单数据
const deptForm = reactive({
  id: null as number | null,
  orgId: null as number | null,
  parentId: null as number | null,
  name: '',
  code: '',
  leader: '',
  tel: '',
  email: '',
  remark: '',
  status: '1'
})

// 表单验证规则
const deptRules: FormRules = {
  orgId: [
    { required: true, message: '请选择所属组织', trigger: 'change' }
  ],
  name: [
    { required: true, message: '请输入部门名称', trigger: 'blur' }
  ],
  code: [
    { required: true, message: '请输入部门编码', trigger: 'blur' },
    { pattern: /^[A-Z0-9-]+$/, message: '部门编码只能包含大写字母、数字和短横线', trigger: 'blur' }
  ]
}

// 对话框标题
const dialogTitle = computed(() => {
  return isEditMode.value ? '编辑部门' : '新增部门'
})

// 加载数据
const loadData = async () => {
  try {
    listLoading.value = true
    const params = {
      orgId: queryForm.orgId,
      name: queryForm.name,
      leader: queryForm.leader
    }

    // 处理日期范围
    if (dateRange.value && dateRange.value.length === 2) {
      params['dateRange'] = dateRange.value
    }

    const response = await departmentApi.queryPageList(params, queryForm.pageNum, queryForm.pageSize)

    if(response.data && response.data.code === 200){
      if(response.data.data){
        tableData.value = response.data.data.list || []
        total.value = response.data.data.total || 0
      }else{
        tableData.value = response.data.list || []
        total.value = response.data.total || 0
      }
    }else if(response.data && Array.isArray(response.data.list)){
      tableData.value = response.data.list || []
      total.value = response.data.total || 0
    }


    // // 处理后端返回的数据结构 R<PageInfo<List<Department>>>
    // if (response.data && response.data.data) {
    //   tableData.value = response.data.data.list || []
    //   total.value = Number(response.data.data.total) || 0
    // } else {
    //   tableData.value = []
    //   total.value = 0
    // }
  }
  catch (error) {
    ElMessage.error('加载部门列表失败')
    console.error(error)
  } finally {
    listLoading.value = false
  }
}

// 加载组织列表
const loadOrgList = async () => {
  try {
    const response = await organizationApi.queryAllList()

    if(response.data && response.data.code === 200) {
      // 标准响应格式：{ code: 200, data: [...] }
      orgList.value = response.data.data || []
    } else if(Array.isArray(response.data)){
      // 如果后端直接返回数据
      orgList.value = response.data
    } else {
      // 其他情况设为空数组
      orgList.value = []
    }
  } catch (error) {
    console.error('加载组织列表失败', error)
    ElMessage.error('加载组织列表失败')
  }
}

// 加载部门列表
const loadDeptList = async () => {
  try {
    const response = await departmentApi.getAllDepartments()
    // 简化响应格式处理
    if (response.data && response.data.code === 200) {
      // 标准响应格式：{ code: 200, data: [...] }
      deptList.value = response.data.data || []
    } else if (Array.isArray(response.data)) {
      // 直接返回数组格式
      deptList.value = response.data
    } else {
      // 其他情况设为空数组
      deptList.value = []
    }
  } catch (error) {
    console.error('加载部门列表失败', error)
  }
}

// 搜索
const handleSearch = () => {
  queryForm.pageNum = 1
  loadData()
}

// 重置
const handleReset = () => {
  queryForm.orgId = null
  queryForm.name = ''
  queryForm.leader = ''
  dateRange.value = null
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
const handleEdit = async (row: Department) => {
  isEditMode.value = true

  try {
    // 获取部门详细信息
    const response = await departmentApi.getById(row.id)

    if(response.data && response.data.code === 200) {
      // 标准响应格式
      const deptDetail = response.data.data

      deptForm.id = deptDetail.id
      deptForm.orgId = deptDetail.orgId
      deptForm.parentId = deptDetail.parentId
      deptForm.name = deptDetail.name
      deptForm.code = deptDetail.code
      deptForm.leader = deptDetail.leader
      deptForm.tel = deptDetail.tel
      deptForm.email = deptDetail.email
      deptForm.remark = deptDetail.remark || deptDetail.description || ''
      deptForm.status = deptDetail.status?.toString() || '1'
    } else {
      // 如果后端直接返回数据
      const deptDetail = response.data
      deptForm.id = deptDetail.id
      deptForm.orgId = deptDetail.orgId
      deptForm.parentId = deptDetail.parentId
      deptForm.name = deptDetail.name
      deptForm.code = deptDetail.code
      deptForm.leader = deptDetail.leader
      deptForm.tel = deptDetail.tel
      deptForm.email = deptDetail.email
      deptForm.remark = deptDetail.remark || deptDetail.description || ''
      deptForm.status = deptDetail.status?.toString() || '1'
    }
  } catch (error) {
    console.error('获取部门详情失败', error)
    // 如果获取详情失败，使用传入的row数据作为备选
    deptForm.id = row.id
    deptForm.orgId = row.orgId
    deptForm.parentId = row.parentId
    deptForm.name = row.name
    deptForm.code = row.code
    deptForm.leader = row.leader
    deptForm.tel = row.tel
    deptForm.email = row.email
    deptForm.remark = row.remark || ''
    deptForm.status = row.status
  }

  dialogVisible.value = true
}

// 删除
const handleDelete = (row: Department) => {
  ElMessageBox.confirm(`确定要删除部门"${row.name}"吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await departmentApi.delete(row.id)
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
  if (selectedRows.value.length === 0) {
    ElMessage.warning('请先选择要删除的部门')
    return
  }

  ElMessageBox.confirm(`确定要删除选中的 ${selectedRows.value.length} 个部门吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const ids = selectedRows.value.map(item => item.id)
      await departmentApi.batchDelete(ids)
      ElMessage.success('批量删除成功')
      loadData()
    } catch (error) {
      ElMessage.error('批量删除失败')
      console.error(error)
    }
  }).catch(() => {})
}

// 表格选择变化
const handleSelectionChange = (selection: Department[]) => {
  selectedRows.value = selection
}

// 提交表单
const handleSubmit = () => {
  if (!formRef.value) return

  formRef.value.validate(async (valid) => {
    if (!valid) return

    try {
      submitLoading.value = true

      const params = { ...deptForm }

      if (isEditMode.value) {
        await departmentApi.update(params)
        ElMessage.success('修改成功')
      } else {
        await departmentApi.add(params)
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
  })
}

// 重置表单
const resetForm = () => {
  deptForm.id = null
  deptForm.orgId = null
  deptForm.parentId = null
  deptForm.name = ''
  deptForm.code = ''
  deptForm.leader = ''
  deptForm.tel = ''
  deptForm.email = ''
  deptForm.remark = ''
  deptForm.status = '1'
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
  loadOrgList()
  loadDeptList()
  loadData()
})
</script>

<style scoped>
.department-container {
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

.department-content {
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
</style>
