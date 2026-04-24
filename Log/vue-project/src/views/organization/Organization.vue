<template>
  <div class="organization-container">
    <div class="page-header">
      <h2>组织架构</h2>
      <p>管理企业的组织架构体系</p>
    </div>

    <div class="organization-content">
      <!-- 视图切换 -->
      <div class="view-toggle mb-3">
        <el-radio-group v-model="currentView" size="small">
          <el-radio label="tree">树形视图</el-radio>
          <el-radio label="list">列表视图</el-radio>
        </el-radio-group>
      </div>

      <!-- 树形视图 -->
      <el-row :gutter="20" v-if="currentView === 'tree'">
        <!-- 左侧：组织树 -->
        <el-col :span="10">
          <el-card class="tree-card">
            <template #header>
              <div class="card-header">
                <span>组织列表</span>
                <div class="header-actions">
                  <el-input
                    v-model="searchText"
                    placeholder="搜索组织"
                    clearable
                    size="small"
                    style="width: 150px"
                    @input="handleSearch"
                  />
                  <el-button size="small" @click="handleExpandAll">
                    <el-icon><Expand /></el-icon>
                  </el-button>
                  <el-button size="small" @click="handleCollapseAll">
                    <el-icon><Fold /></el-icon>
                  </el-button>
                </div>
              </div>
            </template>

            <el-tree
              ref="treeRef"
              :data="orgTree"
              :props="defaultProps"
              node-key="id"
              default-expand-all
              :expand-on-click-node="false"
              draggable
              :filter-node-method="filterNode"
              @node-click="handleNodeClick"
              @node-drop="handleNodeDrop"
            >
              <template #default="{ node, data }">
                <span class="custom-tree-node">
                  <el-icon :size="16" style="margin-right: 5px; vertical-align: middle">
                    <OfficeBuilding v-if="data.type === '公司'" />
                    <Location v-else-if="data.type === '分公司'" />
                    <User v-else />
                  </el-icon>
                  <span>{{ node.label }}</span>
                  <el-tag v-if="data.type" size="small" style="margin-left: 10px">
                    {{ data.type }}
                  </el-tag>
                  <el-tag v-if="data.leader" size="small" type="success" style="margin-left: 5px">
                    {{ data.leader }}
                  </el-tag>
                </span>
              </template>
            </el-tree>

            <div class="tree-footer">
              <el-button type="primary" @click="handleAddOrg" style="width: 100%" v-permission="'org:add'">
                <el-icon><Plus /></el-icon>
                新增组织
              </el-button>
            </div>
          </el-card>
        </el-col>

        <!-- 右侧：组织详情/编辑 -->
        <el-col :span="14">
          <el-card class="detail-card" v-if="selectedOrg">
            <template #header>
              <div class="card-header">
                <span>组织详情</span>
                <div class="header-actions">
                  <el-button type="primary" size="small" @click="handleEditOrg" v-permission="'org:edit'">
                    编辑
                  </el-button>
                  <el-button type="danger" size="small" @click="handleDeleteOrg" v-permission="'org:delete'">
                    删除
                  </el-button>
                </div>
              </div>
            </template>

            <el-descriptions :column="1" border>
              <el-descriptions-item label="组织名称">
                {{ selectedOrg.name }}
              </el-descriptions-item>
              <el-descriptions-item label="组织编码">
                {{ selectedOrg.code }}
              </el-descriptions-item>
              <el-descriptions-item label="组织类型">
                <el-tag>{{ selectedOrg.type }}</el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="负责人">
                {{ selectedOrg.leader || '-' }}
              </el-descriptions-item>
              <el-descriptions-item label="联系电话">
                {{ selectedOrg.tel || '-' }}
              </el-descriptions-item>
              <el-descriptions-item label="邮箱">
                {{ selectedOrg.email || '-' }}
              </el-descriptions-item>
              <el-descriptions-item label="地址">
                {{ selectedOrg.address || '-' }}
              </el-descriptions-item>
              <el-descriptions-item label="状态">
                <el-tag :type="(selectedOrg.status as any) === true || (selectedOrg.status as any) === 1 || (selectedOrg.status as any) === '1' ? 'success' : 'danger'">
                  {{ (selectedOrg.status as any) === true || (selectedOrg.status as any) === 1 || (selectedOrg.status as any) === '1' ? '启用' : '禁用' }}
                </el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="创建时间">
                {{ selectedOrg.createTime }}
              </el-descriptions-item>
            </el-descriptions>
          </el-card>

          <el-card class="empty-card" v-else>
            <el-empty description="请选择一个组织查看详情" />
          </el-card>
        </el-col>
      </el-row>

      <!-- 列表视图 -->
      <el-card v-else>
        <template #header>
          <div class="card-header">
            <span>组织列表</span>
            <div class="header-actions">
              <el-button type="primary" @click="handleAddOrg">
                <el-icon><Plus /></el-icon>
                新增组织
              </el-button>
              <el-button type="danger" @click="handleBatchDelete" :disabled="!multipleSelection.length">
                <el-icon><Delete /></el-icon>
                批量删除
              </el-button>
            </div>
          </div>
        </template>

        <!-- 搜索表单 -->
        <el-form :inline="true" :model="queryForm" class="search-form mb-3">
          <el-form-item label="组织名称">
            <el-input v-model="queryForm.name" placeholder="请输入组织名称" clearable />
          </el-form-item>
          <el-form-item label="组织类型">
            <el-select v-model="queryForm.type" placeholder="请选择组织类型" clearable>
              <el-option label="公司" value="公司" />
              <el-option label="分公司" value="分公司" />
              <el-option label="事业部" value="事业部" />
              <el-option label="部门" value="部门" />
            </el-select>
          </el-form-item>
          <el-form-item label="负责人">
            <el-input v-model="queryForm.leader" placeholder="请输入负责人" clearable />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleQuery">查询</el-button>
            <el-button @click="resetQuery">重置</el-button>
          </el-form-item>
        </el-form>

        <!-- 组织列表 -->
        <el-table
          :data="orgList"
          v-loading="loading"
          @selection-change="handleSelectionChange"
        >
          <el-table-column type="selection" width="55" />
          <el-table-column prop="name" label="组织名称" width="150" />
          <el-table-column prop="code" label="组织编码" width="120" />
          <el-table-column prop="type" label="组织类型" width="100">
            <template #default="{ row }">
              <el-tag>{{ row.type }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="leader" label="负责人" width="100" />
          <el-table-column prop="tel" label="联系电话" width="120" />
          <el-table-column prop="email" label="邮箱" width="180" />
          <el-table-column prop="status" label="状态" width="80">
            <template #default="{ row }">
              <el-tag :type="(row.status as any) === true || (row.status as any) === 1 || (row.status as any) === '1' ? 'success' : 'danger'">
                {{ (row.status as any) === true || (row.status as any) === 1 || (row.status as any) === '1' ? '启用' : '禁用' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="创建时间" width="150" />
          <el-table-column label="操作" width="180" fixed="right">
            <template #default="{ row }">
              <el-button size="small" @click="handleEdit(row)">编辑</el-button>
              <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
              <el-dropdown size="small" trigger="click" style="margin-left: 5px">
                <el-button size="small">
                  更多 <el-icon><ArrowDown /></el-icon>
                </el-button>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item @click="handleView(row)">查看</el-dropdown-item>
                    <el-dropdown-item @click="handleAddChild(row)">添加子组织</el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </template>
          </el-table-column>
        </el-table>

        <!-- 分页 -->
        <el-pagination
          v-model:current-page="pagination.currentPage"
          v-model:page-size="pagination.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
          style="margin-top: 20px; text-align: right;"
        />
      </el-card>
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
        :model="orgForm"
        :rules="orgRules"
        label-width="100px"
      >
        <el-form-item label="上级组织" prop="parentId">
          <el-tree-select
            v-model="orgForm.parentId"
            :data="orgTree"
            :props="defaultProps"
            placeholder="请选择上级组织"
            check-strictly
            :render-after-expand="false"
            style="width: 100%"
          />
        </el-form-item>

        <el-form-item label="组织名称" prop="name">
          <el-input
            v-model="orgForm.name"
            placeholder="请输入组织名称"
          />
        </el-form-item>

        <el-form-item label="组织编码" prop="code">
          <el-input
            v-model="orgForm.code"
            placeholder="请输入组织编码（如：IT-DEPT）"
          />
        </el-form-item>

        <el-form-item label="组织类型" prop="type">
          <el-select v-model="orgForm.type" placeholder="请选择组织类型" style="width: 100%">
            <el-option label="公司" value="公司" />
            <el-option label="分公司" value="分公司" />
            <el-option label="事业部" value="事业部" />
            <el-option label="部门" value="部门" />
          </el-select>
        </el-form-item>

        <el-form-item label="负责人" prop="leader">
          <el-input
            v-model="orgForm.leader"
            placeholder="请输入负责人姓名"
          />
        </el-form-item>

        <el-form-item label="联系电话" prop="tel">
          <el-input
            v-model="orgForm.tel"
            placeholder="请输入联系电话"
          />
        </el-form-item>

        <el-form-item label="邮箱" prop="email">
          <el-input
            v-model="orgForm.email"
            placeholder="请输入邮箱地址"
          />
        </el-form-item>

        <el-form-item label="地址" prop="address">
          <el-input
            v-model="orgForm.address"
            type="textarea"
            :rows="2"
            placeholder="请输入地址"
          />
        </el-form-item>

        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="orgForm.status">
            <el-radio :label="1">启用</el-radio>
            <el-radio :label="0">禁用</el-radio>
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
import { ref, reactive, computed, watch, onMounted } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import {
  OfficeBuilding,
  Location,
  User,
  Plus,
  Expand,
  Fold,
  Delete,
  ArrowDown
} from '@element-plus/icons-vue'
import type { ElTree } from 'element-plus'
import { organizationApi } from '@/api/organization-api'

// 定义组织类型
interface Organization {
  id: number
  parentId: number
  name: string
  code: string
  type: string
  leader: string
  tel: string
  email: string
  address: string
  status: string | number | boolean
  createTime: string
  children?: Organization[]
}

// 当前视图类型
const currentView = ref<'tree' | 'list'>('tree')

// 树引用
const treeRef = ref<InstanceType<typeof ElTree>>()
// 组织树数据
const orgTree = ref<Organization[]>([])
// 组织列表数据
const orgList = ref<Organization[]>([])
// 选中的组织
const selectedOrg = ref<Organization | null>(null)
// 对话框显示状态
const dialogVisible = ref(false)
// 是否为编辑模式
const isEditMode = ref(false)
// 提交加载状态
const submitLoading = ref(false)
// 表单引用
const formRef = ref<FormInstance>()
// 搜索文本
const searchText = ref('')
// 多选列表
const multipleSelection = ref<Organization[]>([])
// 加载状态
const loading = ref(false)

// 查询表单
const queryForm = reactive({
  name: '',
  type: '',
  leader: ''
})

// 分页参数
const pagination = reactive({
  currentPage: 1,
  pageSize: 10,
  total: 0
})

// 组织表单数据
const orgForm = reactive({
  id: null as number | null,
  parentId: null as number | null,
  name: '',
  code: '',
  type: '',
  leader: '',
  tel: '',
  email: '',
  address: '',
  status: 1 as number | boolean
})

// 树配置
const defaultProps = {
  children: 'children',
  label: 'name',
  value: 'id'
}

// 表单验证规则
const orgRules: FormRules = {
  name: [
    { required: true, message: '请输入组织名称', trigger: 'blur' }
  ],
  code: [
    { required: true, message: '请输入组织编码', trigger: 'blur' },
    { pattern: /^[A-Z0-9-]+$/, message: '组织编码只能包含大写字母、数字和短横线', trigger: 'blur' }
  ],
  type: [
    { required: true, message: '请选择组织类型', trigger: 'change' }
  ]
}

// 对话框标题
const dialogTitle = computed(() => {
  return isEditMode.value ? '编辑组织' : '新增组织'
})

// 监听搜索文本变化
watch(searchText, (val) => {
  treeRef.value?.filter(val)
})

// 过滤节点
const filterNode = (value: string, data: Organization) => {
  if (!value) return true
  return data.name.includes(value) || data.leader?.includes(value)
}

// 加载组织树
const loadOrgTree = async () => {
  try {
    const response = await organizationApi.getTree()
    //根据后端返回的数据结构进行调整
    if(response.data && response.data.code === 200) {

    }else if(Array.isArray(response.data)){
      //如果后端直接返回数据
      orgTree.value = response.data


  }else {

      orgTree.value = []
      ElMessage.error("获取组织树数据失败")
    }
  } catch (error) {
    ElMessage.error('加载组织树失败')
    console.error(error)
  }
}

// 加载组织列表
const loadOrgList = async () => {
  try {
    loading.value = true
    const response = await organizationApi.queryPageList(queryForm, pagination.currentPage, pagination.pageSize)
    // 根据后端返回的数据结构进行调整
    if (response.data && response.data.code === 200) {
      // 标准响应格式：response.data.data 包含分页数据
      if (response.data.data) {
        orgList.value = response.data.data.list || []
        pagination.total = response.data.data.total || 0
      } else {
        // 如果后端直接返回分页数据
        orgList.value = response.data.list || []
        pagination.total = response.data.total || 0
      }
    } else if (response.data && Array.isArray(response.data.list)) {
      // 如果后端直接返回分页格式
      orgList.value = response.data.list
      pagination.total = response.data.total || 0
    } else {
      ElMessage.error("获取组织列表数据失败")
      pagination.total = orgList.value.length
    }
  } catch (error) {
    ElMessage.error('加载组织列表失败')
    console.error(error)
  } finally {
    loading.value = false
  }
}

// 节点点击
const handleNodeClick = (data: Organization) => {
  selectedOrg.value = data
}

// 节点拖拽
const handleNodeDrop = (draggingNode: any, dropNode: any, dropType: string) => {
  ElMessageBox.confirm('确定要调整该组织的位置吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    ElMessage.success('组织结构调整成功')
    loadOrgTree()
  }).catch(() => {
    // 取消操作，需要恢复原位置（简化处理，实际应该重新加载）
    loadOrgTree()
  })
}

// 展开全部
const handleExpandAll = () => {
  if (treeRef.value) {
// 使用递归方式展开所有节点
    const expandNode = (node: any) => {
      if (node) {
        node.expanded = true
        if (node.children) {
          node.children.forEach(expandNode)
        }
      }
    }
    orgTree.value.forEach(expandNode)
  }
}

// 折叠全部
const handleCollapseAll = () => {
  if (treeRef.value) {
// 使用递归方式折叠所有节点
    const collapseNode = (node: any) => {
      if (node) {
        node.expanded = false
        if (node.children) {
          node.children.forEach(collapseNode)
        }
      }
    }
    orgTree.value.forEach(collapseNode)
  }
}

// 搜索
const handleSearch = () => {
  // 由 watch 自动处理
}

// 切换视图
const toggleView = (view: 'tree' | 'list') => {
  currentView.value = view
  if (view === 'list') {
    loadOrgList()
  }
}

// 处理查询
const handleQuery = () => {
  pagination.currentPage = 1
  loadOrgList()
}

// 重置查询
const resetQuery = () => {
  queryForm.name = ''
  queryForm.type = ''
  queryForm.leader = ''
  pagination.currentPage = 1
  loadOrgList()
}

// 处理分页大小变化
const handleSizeChange = (size: number) => {
  pagination.pageSize = size
  loadOrgList()
}

// 处理当前页变化
const handleCurrentChange = (page: number) => {
  pagination.currentPage = page
  loadOrgList()
}

// 处理多选
const handleSelectionChange = (selection: Organization[]) => {
  multipleSelection.value = selection
}

// 批量删除
const handleBatchDelete = () => {
  if (!multipleSelection.value.length) {
    ElMessage.warning('请至少选择一项')
    return
  }

  ElMessageBox.confirm(`确定要删除选中的 ${multipleSelection.value.length} 项吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    // 模拟删除操作
    ElMessage.success('批量删除成功')
    loadOrgList()
  }).catch(() => {})
}

// 查看组织
const handleView = (row: Organization) => {
  selectedOrg.value = row
  currentView.value = 'tree'
}

// 编辑组织
const handleEdit = (row: Organization) => {
  isEditMode.value = true
  orgForm.id = row.id
  orgForm.parentId = row.parentId
  orgForm.name = row.name
  orgForm.code = row.code
  orgForm.type = row.type
  orgForm.leader = row.leader || ''
  orgForm.tel = row.tel || ''
  orgForm.email = row.email || ''
  orgForm.address = row.address || ''
  orgForm.status = (row.status as any) === true ? 1 : ((row.status as any) === false ? 0 : (typeof row.status === 'number' ? row.status : Number(row.status) || 1))
  dialogVisible.value = true
}

// 删除组织
const handleDelete = (row: Organization) => {
  ElMessageBox.confirm(`确定要删除组织"${row.name}"吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      // 模拟删除操作
      ElMessage.success('删除成功')
      if (currentView.value === 'list') {
        loadOrgList()
      } else {
        loadOrgTree()
      }
    } catch (error) {
      ElMessage.error('删除失败')
    }
  }).catch(() => {})
}

// 添加子组织
const handleAddChild = (row: Organization) => {
  isEditMode.value = false
  resetForm()
  orgForm.parentId = row.id
  dialogVisible.value = true
}

// 新增组织
const handleAddOrg = () => {
  isEditMode.value = false
  resetForm()
  // 如果有选中的组织，默认设置为其子组织
  if (selectedOrg.value) {
    orgForm.parentId = selectedOrg.value.id
  }
  dialogVisible.value = true
}

// 编辑组织（树形视图）
const handleEditOrg = () => {
  if (!selectedOrg.value) {
    ElMessage.warning('请先选择一个组织')
    return
  }
  isEditMode.value = true
  orgForm.id = selectedOrg.value.id
  orgForm.parentId = selectedOrg.value.parentId
  orgForm.name = selectedOrg.value.name
  orgForm.code = selectedOrg.value.code
  orgForm.type = selectedOrg.value.type
  orgForm.leader = selectedOrg.value.leader || ''
  orgForm.tel = selectedOrg.value.tel || ''
  orgForm.email = selectedOrg.value.email || ''
  orgForm.address = selectedOrg.value.address || ''
  orgForm.status = (selectedOrg.value.status as any) === true ? 1 : ((selectedOrg.value.status as any) === false ? 0 : (typeof selectedOrg.value.status === 'number' ? selectedOrg.value.status : Number(selectedOrg.value.status) || 1))
  dialogVisible.value = true
}

// 删除组织（树形视图）
const handleDeleteOrg = () => {
  if (!selectedOrg.value) {
    ElMessage.warning('请先选择一个组织')
    return
  }
  ElMessageBox.confirm(`确定要删除组织"${selectedOrg.value.name}"吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    ElMessage.success('删除成功')
    selectedOrg.value = null
    loadOrgTree()
  }).catch(() => {})
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return

  formRef.value.validate(async (valid) => {
    if (!valid) return

    submitLoading.value = true
    try {
      // 确保status是数字类型
      const formData = {
        ...orgForm,
        status: (orgForm.status as any) === true ? 1 : ((orgForm.status as any) === false ? 0 : orgForm.status)
      };

      if (isEditMode.value) {
        // 编辑模式
        await organizationApi.update(formData);
        ElMessage.success('修改成功');
      } else {
        // 新增模式
        await organizationApi.add(formData);
        ElMessage.success('新增成功');
      }

      dialogVisible.value = false;
      if (currentView.value === 'list') {
        loadOrgList();
      }
      loadOrgTree();
    } catch (error) {
      ElMessage.error(isEditMode.value ? '修改失败' : '新增失败');
      console.error(error);
    } finally {
      submitLoading.value = false;
    }
  });
}

// 重置表单
const resetForm = () => {
  orgForm.id = null
  orgForm.parentId = null
  orgForm.name = ''
  orgForm.code = ''
  orgForm.type = ''
  orgForm.leader = ''
  orgForm.tel = ''
  orgForm.email = ''
  orgForm.address = ''
  orgForm.status = 1 as number
  formRef.value?.clearValidate()
}

// 初始化
onMounted(() => {
  loadOrgTree()
})
</script>

<style scoped>
.organization-container {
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

.organization-content {
  background: #fff;
  padding: 20px;
  border-radius: 4px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-actions {
  display: flex;
  gap: 10px;
  align-items: center;
}

.view-toggle {
  margin-bottom: 15px;
}

.mb-3 {
  margin-bottom: 1rem;
}

.tree-card {
  height: calc(100vh - 200px);
  overflow-y: auto;
}

.custom-tree-node {
  flex: 1;
  display: flex;
  align-items: center;
  font-size: 14px;
}

.tree-footer {
  margin-top: 15px;
  padding-top: 15px;
  border-top: 1px solid #ebeef5;
}

.detail-card {
  min-height: calc(100vh - 200px);
}

.empty-card {
  min-height: calc(100vh - 200px);
  display: flex;
  align-items: center;
  justify-content: center;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

.search-form {
  margin-bottom: 20px;
}
</style>
