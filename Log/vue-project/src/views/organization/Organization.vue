<template>
  <div class="organization-container">
    <div class="page-header">
      <h2>组织架构</h2>
      <p>管理企业的组织架构体系</p>
    </div>

    <div class="organization-content">
      <el-row :gutter="20">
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
              <el-button type="primary" @click="handleAddOrg" style="width: 100%">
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
                  <el-button type="primary" size="small" @click="handleEditOrg">
                    编辑
                  </el-button>
                  <el-button type="danger" size="small" @click="handleDeleteOrg">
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
                <el-tag :type="selectedOrg.status === '1' ? 'success' : 'danger'">
                  {{ selectedOrg.status === '1' ? '启用' : '禁用' }}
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
import { ref, reactive, computed, watch, onMounted } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import {
  OfficeBuilding,
  Location,
  User,
  Plus,
  Expand,
  Fold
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
  status: string
  createTime: string
  children?: Organization[]
}

// 树引用
const treeRef = ref<InstanceType<typeof ElTree>>()
// 组织树数据
const orgTree = ref<Organization[]>([])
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
  status: '1'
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
    if (response.data && response.data.data) {
      orgTree.value = response.data.data
    } else {
      // 模拟数据
      orgTree.value = [
        {
          id: 1, parentId: 0, name: '总公司', code: 'HEAD', type: '公司',
          leader: '张三', tel: '010-12345678', email: 'head@company.com',
          address: '北京市朝阳区', status: '1', createTime: '2024-01-01 10:00:00',
          children: [
            {
              id: 2, parentId: 1, name: '北京分公司', code: 'BJ', type: '分公司',
              leader: '李四', tel: '010-87654321', email: 'bj@company.com',
              address: '北京市海淀区', status: '1', createTime: '2024-01-02 10:00:00',
              children: [
                {
                  id: 4, parentId: 2, name: '技术部', code: 'BJ-TECH', type: '部门',
                  leader: '王五', tel: '010-11111111', email: 'bj-tech@company.com',
                  address: '', status: '1', createTime: '2024-01-04 10:00:00'
                }
              ]
            },
            {
              id: 3, parentId: 1, name: '上海分公司', code: 'SH', type: '分公司',
              leader: '赵六', tel: '021-87654321', email: 'sh@company.com',
              address: '上海市浦东新区', status: '1', createTime: '2024-01-03 10:00:00'
            }
          ]
        }
      ]
    }
  } catch (error) {
    ElMessage.error('加载组织树失败')
    console.error(error)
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
    treeRef.value.store.nodesMap.forEach((node: any) => {
      node.expanded = true
    })
  }
}

// 折叠全部
const handleCollapseAll = () => {
  if (treeRef.value) {
    treeRef.value.store.nodesMap.forEach((node: any) => {
      node.expanded = false
    })
  }
}

// 搜索
const handleSearch = () => {
  // 由 watch 自动处理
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

// 编辑组织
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
  orgForm.status = selectedOrg.value.status
  dialogVisible.value = true
}

// 删除组织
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
const handleSubmit = () => {
  if (!formRef.value) return

  formRef.value.validate((valid) => {
    if (!valid) return

    submitLoading.value = true
    setTimeout(() => {
      submitLoading.value = false
      dialogVisible.value = false
      ElMessage.success(isEditMode.value ? '修改成功' : '新增成功')
      loadOrgTree()
    }, 500)
  })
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
  orgForm.status = '1'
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
</style>
