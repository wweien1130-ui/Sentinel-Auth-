<template>
  <div class="position-container">
    <div class="page-header">
      <h2>职位管理</h2>
      <p>管理企业各职位体系</p>
    </div>

    <div class="position-content">
      <!-- 搜索表单 -->
      <el-form :inline="true" :model="queryForm" class="search-form">
        <el-form-item label="所属部门">
          <el-select
            v-model="queryForm.deptId"
            placeholder="请选择部门"
            clearable
            filterable
            style="width: 200px"
          >
            <el-option
              v-for="dept in deptList"
              :key="dept.id"
              :label="dept.name"
              :value="dept.id"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="职位名称">
          <el-input
            v-model="queryForm.name"
            placeholder="请输入职位名称"
            clearable
            style="width: 200px"
            @keyup.enter="handleSearch"
          />
        </el-form-item>

        <el-form-item label="职位级别">
          <el-select
            v-model="queryForm.levelType"
            placeholder="请选择级别类型"
            clearable
            style="width: 150px"
          >
            <el-option label="技术序列" value="P" />
            <el-option label="管理序列" value="M" />
            <el-option label="专业序列" value="S" />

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
          <el-button type="primary" @click="handleAdd" v-permission="'position:add'">
            <el-icon><Plus /></el-icon>
            新增
          </el-button>
          <el-button
            type="danger"
            @click="handleBatchDelete"
            :disabled="selectedRows.length === 0"
            v-permission="'position:batchDelete'"
          >
            <el-icon><Delete /></el-icon>
            批量删除
          </el-button>
        </el-form-item>
      </el-form>

      <!-- 职位列表表格 -->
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

        <el-table-column prop="name" label="职位名称" align="center" header-align="center" />

        <el-table-column prop="code" label="职位编码" align="center" header-align="center" />

        <el-table-column prop="deptName" label="所属部门" align="center" header-align="center" />

        <el-table-column label="职位级别" align="center" header-align="center">
          <template #default="scope">
            <el-tag :type="getLevelTypeTag(scope.row.levelType)">
              {{ getLevelText(scope.row.level) }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="level" label="级别" width="100" align="center" header-align="center" />

        <el-table-column prop="headcount" label="编制人数" align="center" header-align="center" />

        <el-table-column prop="currentCount" label="当前人数" align="center" header-align="center">
          <template #default="scope">
            <el-tag :type="getCurrentCountType(scope.row)">
              {{ scope.row.currentCount }} / {{ scope.row.headcount }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="状态" align="center" header-align="center">
          <template #default="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'">
              {{ scope.row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="操作" align="center" header-align="center" width="200">
          <template #default="scope">
            <el-button type="primary" size="small" @click="handleEdit(scope.row)" v-permission="'position:edit'">
              编辑
            </el-button>
            <el-button type="danger" size="small" @click="handleDelete(scope.row)" v-permission="'position:delete'">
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
        :model="positionForm"
        :rules="positionRules"
        label-width="100px"
      >
        <el-form-item label="所属部门" prop="deptId">
          <el-select
            v-model="positionForm.deptId"
            placeholder="请选择所属部门"
            style="width: 100%"
            filterable
          >
            <el-option
              v-for="dept in deptList"
              :key="dept.id"
              :label="dept.name"
              :value="dept.id"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="职位名称" prop="name">
          <el-input
            v-model="positionForm.name"
            placeholder="请输入职位名称（如：高级 Java 工程师）"
          />
        </el-form-item>

        <el-form-item label="职位编码" prop="code">
          <el-input
            v-model="positionForm.code"
            placeholder="请输入职位编码（如：JAVA-SENIOR）"
          />
        </el-form-item>

        <el-form-item label="职位级别" prop="level">
          <el-select v-model="positionForm.level" placeholder="请选择职位级别" style="width: 100%">
            <!-- 技术序列 (P) -->
            <el-option-group label="技术序列 (P)">
              <el-option label="P1 - 初级工程师" value="P1" />
              <el-option label="P2 - 中级工程师" value="P2" />
              <el-option label="P3 - 高级工程师" value="P3" />
              <el-option label="P4 - 资深工程师" value="P4" />
              <el-option label="P5 - 架构师" value="P5" />
              <el-option label="P6 - 首席架构师" value="P6" />
            </el-option-group>

            <!-- 管理序列 (M) -->
            <el-option-group label="管理序列 (M)">
              <el-option label="M1 - 主管" value="M1" />
              <el-option label="M2 - 经理" value="M2" />
              <el-option label="M3 - 高级经理" value="M3" />
              <el-option label="M4 - 总监" value="M4" />
              <el-option label="M5 - 高级总监" value="M5" />
            </el-option-group>

            <!-- 专业序列 (S) -->
            <el-option-group label="专业序列 (S)">
              <el-option label="S1 - 专员" value="S1" />
              <el-option label="S2 - 高级专员" value="S2" />
              <el-option label="S3 - 专家" value="S3" />
              <el-option label="S4 - 资深专家" value="S4" />
              <el-option label="S5 - 首席专家" value="S5" />
            </el-option-group>
          </el-select>
        </el-form-item>

        <el-form-item label="编制人数" prop="headcount">
          <el-input-number
            v-model="positionForm.headcount"
            :min="0"
            :max="999"
            style="width: 100%"
          />
        </el-form-item>

        <el-form-item label="职位描述" prop="description">
          <el-input
            v-model="positionForm.description"
            type="textarea"
            :rows="4"
            placeholder="请输入职位描述和职责要求"
          />
        </el-form-item>

        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="positionForm.status">
            <el-radio label=1>启用</el-radio>
            <el-radio label=0>禁用</el-radio>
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
import { positionApi } from '@/api/position-api'
import { departmentApi } from '@/api/department-api'
import Constants from '@/utils/constants'

// 定义职位类型
interface Position {
  id: number
  deptId: number
  deptName: string
  name: string
  code: string
  level: string
  levelType: string
  description: string
  headcount: number
  currentCount: number
  status: string | number
  createdAt: string
}

// 列表数据
const tableData = ref<Position[]>([])
// 加载状态
const listLoading = ref(false)
// 总条数
const total = ref(0)
// 选中的行
const selectedRows = ref<Position[]>([])
// 对话框显示状态
const dialogVisible = ref(false)
// 是否为编辑模式
const isEditMode = ref(false)
// 提交加载状态
const submitLoading = ref(false)
// 表单引用
const formRef = ref<FormInstance>()
// 部门列表
const deptList = ref<any[]>([])

// 查询表单
const queryForm = reactive({
  deptId: null as number | null,
  name: '',
  levelType: '',
  pageNum: 1,
  pageSize: Constants.PAGE_SIZE
})

// 职位表单数据
const positionForm = reactive({
  id: null as number | null,
  deptId: null as number | null,
  name: '',
  code: '',
  level: '',
  description: '',
  headcount: 0,
  status: 1
})

// 表单验证规则
const positionRules: FormRules = {
  deptId: [
    { required: true, message: '请选择所属部门', trigger: 'change' }
  ],
  name: [
    { required: true, message: '请输入职位名称', trigger: 'blur' }
  ],
  code: [
    { required: true, message: '请输入职位编码', trigger: 'blur' },
    { pattern: /^[A-Z0-9-]+$/, message: '职位编码只能包含大写字母、数字和短横线', trigger: 'blur' }
  ],
  level: [
    { required: true, message: '请选择职位级别', trigger: 'change' }
  ]
}

// 对话框标题
const dialogTitle = computed(() => {
  return isEditMode.value ? '编辑职位' : '新增职位'
})

// 获取级别类型标签
const getLevelTypeTag = (levelType: string) => {
  if (levelType === 'P' || levelType.startsWith('P')) return 'success'
  if (levelType === 'M' || levelType.startsWith('M')) return 'warning'
  if (levelType === 'S' || levelType.startsWith('S')) return 'info'
  return 'success'
}

// 获取级别文本
const getLevelText = (level: string) => {
  const levelMap: Record<string, string> = {
    // 技术序列
    'P1': '初级工程师',
    'P2': '中级工程师',
    'P3': '高级工程师',
    'P4': '资深工程师',
    'P5': '架构师',
    'P6': '首席架构师',

    // 管理序列
    'M1': '主管',
    'M2': '经理',
    'M3': '高级经理',
    'M4': '总监',
    'M5': '高级总监',

    // 专业序列
    'S1': '专员',
    'S2': '高级专员',
    'S3': '专家',
    'S4': '资深专家',
    'S5': '首席专家'
  }
  return levelMap[level] || level
}

// 获取当前人数标签类型
const getCurrentCountType = (row: Position) => {
  const ratio = row.currentCount / row.headcount
  if (ratio >= 1) return 'danger'
  if (ratio >= 0.8) return 'warning'
  return 'success'
}

// 加载数据
const loadData = async () => {
  try {
    listLoading.value = true
    const params = {
      deptId: queryForm.deptId,
      name: queryForm.name,
      levelType: queryForm.levelType
    }

    const response = await positionApi.queryPageList(params, queryForm.pageNum, queryForm.pageSize)

    // 处理后端返回的数据结构 R<PageInfo<List<Position>>>

    /*if(response.data.data && response.data.code === 200){
      if(response.data.data){
        tableData.value = response.data.data.list || []
        total.value = Number(response.data.data.total) || 0
      }else{
        tableData.value = response.data.list || []
        total.value = Number(response.data.total) || 0
      }
    }else if(Array.isArray(response.data.data)){
      total.value = Number(response.data.data.total) || 0
      total.value = Number(response.data.data.total) || 0
    }else {
      // 模拟数据
      tableData.value = [
        {
          id: 1, deptId: 1, deptName: '技术部', name: '高级 Java 工程师',
          code: 'JAVA-SENIOR', level: 'P3', levelType: 'P',
          description: '负责 Java 后端开发', headcount: 10, currentCount: 8,
          status: 1, createdAt: '2024-01-01 10:00:00'
        },
        {
          id: 2, deptId: 1, deptName: '技术部', name: '技术经理',
          code: 'TECH-MGR', level: 'M2', levelType: 'M',
          description: '负责技术团队管理', headcount: 2, currentCount: 2,
          status: 1, createdAt: '2024-01-02 10:00:00'
        }
      ]
      total.value = 2
    }*/

// response.data 就是 PageInfo 对象，包含 list 和 total 字段
    if (response.data && response.data.code === 200 && response.data.data) {
      tableData.value = response.data.data.list || []
      total.value = Number(response.data.data.total) || 0
    } else if (response.data && response.data.list) {
      // 兼容其他返回格式
      tableData.value = response.data.list || []
      total.value = Number(response.data.total) || 0
    } else {
      // 没有数据
      tableData.value = []
      total.value = 0
    }
    /*if (response.data && response.data.data) {
      tableData.value = response.data.data.list || []
      total.value = Number(response.data.data.total) || 0
    } else {
      // 模拟数据
      tableData.value = [
        {
          id: 1, deptId: 1, deptName: '技术部', name: '高级 Java 工程师',
          code: 'JAVA-SENIOR', level: 'P3', levelType: 'P',
          description: '负责 Java 后端开发', headcount: 10, currentCount: 8,
          status: 1, createdAt: '2024-01-01 10:00:00'
        },
        {
          id: 2, deptId: 1, deptName: '技术部', name: '技术经理',
          code: 'TECH-MGR', level: 'M2', levelType: 'M',
          description: '负责技术团队管理', headcount: 2, currentCount: 2,
          status: 1, createdAt: '2024-01-02 10:00:00'
        }
      ]
      total.value = 2
    }*/
  } catch (error) {
    ElMessage.error('加载职位列表失败')
    console.error(error)
  } finally {
    listLoading.value = false
  }
}

// 加载部门列表
const loadDeptList = async () => {
  try {
    const response = await departmentApi.getAllDepartments()
    if (response.data  && response.data.code === 200) {
      deptList.value = response.data.data || []
    } else if(Array.isArray(response.data)){
      deptList.value = response.data
    }else{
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
  queryForm.deptId = null
  queryForm.name = ''
  queryForm.levelType = ''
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
const handleEdit = (row: Position) => {
  isEditMode.value = true
  positionForm.id = row.id
  positionForm.deptId = row.deptId
  positionForm.name = row.name
  positionForm.code = row.code
  positionForm.level = row.level
  positionForm.description = row.description || ''
  positionForm.headcount = row.headcount
  positionForm.status = row.status as number
  dialogVisible.value = true
}

// 删除
const handleDelete = (row: Position) => {
  ElMessageBox.confirm(`确定要删除职位"${row.name}"吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await positionApi.delete(row.id)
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
  ElMessageBox.confirm(`确定要删除选中的 ${selectedRows.value.length} 个职位吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const ids = selectedRows.value.map(item => item.id)
      await positionApi.batchDelete(ids)
      ElMessage.success('批量删除成功')
      loadData()
    } catch (error) {
      ElMessage.error('批量删除失败')
      console.error(error)
    }
  }).catch(() => {})
}

// 表格选择变化
const handleSelectionChange = (selection: Position[]) => {
  selectedRows.value = selection
}

// 提交表单
const handleSubmit = () => {
  if (!formRef.value) return


  formRef.value.validate(async (valid) => {
    if (!valid) return

    try {
      submitLoading.value = true

      const params = {
        ...positionForm,
        levelType: positionForm.level.charAt(0)  // 取第一个字符作为levelType
      }

      if (isEditMode.value) {
        await positionApi.update(params)
        ElMessage.success('修改成功')
      } else {
        await positionApi.add(params)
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
  positionForm.id = null
  positionForm.deptId = null
  positionForm.name = ''
  positionForm.code = ''
  positionForm.level = ''
  positionForm.description = ''
  positionForm.headcount = 0
  positionForm.status = 1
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
  loadDeptList()
  loadData()
})
</script>

<style scoped>
.position-container {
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

.position-content {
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
