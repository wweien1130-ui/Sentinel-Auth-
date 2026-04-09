<template>
  <div class="salary-template">
    <el-card class="template-card">
      <template #header>
        <div class="card-header">
          <span>工资模板管理</span>
          <el-button type="primary" @click="openAddTemplateDialog">添加模板</el-button>
        </div>
      </template>
      <div class="template-content">
        <el-table :data="templates" style="width: 100%">
          <el-table-column prop="positionLevel" label="职级" width="120" />
          <el-table-column prop="baseSalary" label="基本工资" width="120">
            <template #default="scope">
              ¥{{ scope.row.baseSalary }}
            </template>
          </el-table-column>
          <el-table-column prop="allowance" label="津贴" width="100">
            <template #default="scope">
              ¥{{ scope.row.allowance }}
            </template>
          </el-table-column>
          <el-table-column prop="description" label="描述" />
          <el-table-column prop="isActive" label="状态" width="100">
            <template #default="scope">
              <el-tag :type="scope.row.isActive === 1 ? 'success' : 'danger'">
                {{ scope.row.isActive === 1 ? '启用' : '禁用' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="200" fixed="right">
            <template #default="scope">
              <el-button size="small" @click="openEditTemplateDialog(scope.row)">编辑</el-button>
              <el-button size="small" type="success" @click="activateTemplate(scope.row)" :disabled="scope.row.isActive === 1">激活</el-button>
              <el-button size="small" type="danger" @click="deleteTemplate(scope.row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </el-card>

    <!-- 添加/编辑模板对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogType === 'add' ? '添加工资模板' : '编辑工资模板'"
      width="500px"
    >
      <el-form :model="templateForm" :rules="rulesForm" ref="templateFormRef" label-width="120px">
        <el-form-item label="职级" prop="positionLevel">
          <el-input v-model="templateForm.positionLevel" placeholder="请输入职级" />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="templateForm.description" type="textarea" placeholder="请输入描述" />
        </el-form-item>
        <el-form-item label="基本工资" prop="baseSalary">
          <el-input-number v-model="templateForm.baseSalary" :min="0" :precision="2" />
        </el-form-item>
        <el-form-item label="津贴" prop="allowance">
          <el-input-number v-model="templateForm.allowance" :min="0" :precision="2" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="templateForm.isActive" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="saveTemplate">保存</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getSalaryTemplateList, saveSalaryTemplate, activateSalaryTemplate, deleteSalaryTemplate } from '@/api/salary-template-api'

const templates = ref([])
const orgId = ref<number>(1)

const dialogVisible = ref(false)
const dialogType = ref('add')
const templateFormRef = ref()
const templateForm = ref({
  templateId: 0,
  orgId: 1,
  positionLevel: '',
  description: '',
  baseSalary: 0,
  allowance: 0,
  isActive: 1
})

const rulesForm = {
  positionLevel: [{ required: true, message: '请输入职级', trigger: 'blur' }],
  baseSalary: [{ required: true, message: '请输入基本工资', trigger: 'blur' }]
}

const loadTemplates = async () => {
  try {
    const res = await getSalaryTemplateList(orgId.value)
    templates.value = res.data || []
  } catch (error) {
    console.error('加载工资模板失败:', error)
  }
}

const openAddTemplateDialog = () => {
  dialogType.value = 'add'
  templateForm.value = {
    templateId: 0,
    orgId: orgId.value,
    positionLevel: '',
    description: '',
    baseSalary: 0,
    allowance: 0,
    isActive: 1
  }
  dialogVisible.value = true
}

const openEditTemplateDialog = (row: any) => {
  dialogType.value = 'edit'
  templateForm.value = {
    templateId: row.templateId,
    orgId: row.orgId,
    positionLevel: row.positionLevel,
    description: row.description || '',
    baseSalary: row.baseSalary,
    allowance: row.allowance,
    isActive: row.isActive
  }
  dialogVisible.value = true
}

const saveTemplate = async () => {
  if (!templateFormRef.value) return
  
  await templateFormRef.value.validate(async (valid: boolean) => {
    if (valid) {
      try {
        const res = await saveSalaryTemplate(templateForm.value)
        if (res.code === 200) {
          ElMessage.success(dialogType.value === 'add' ? '添加成功' : '更新成功')
          dialogVisible.value = false
          loadTemplates()
        }
      } catch (error) {
        ElMessage.error('操作失败，请重试')
      }
    }
  })
}

const activateTemplate = async (row: any) => {
  try {
    const res = await activateSalaryTemplate(row.templateId)
    if (res.code === 200) {
      ElMessage.success('激活成功')
      loadTemplates()
    }
  } catch (error) {
    ElMessage.error('激活失败，请重试')
  }
}

const deleteTemplate = async (row: any) => {
  try {
    await ElMessageBox.confirm('确定要删除这个工资模板吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const res = await deleteSalaryTemplate(row.templateId)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      loadTemplates()
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败，请重试')
    }
  }
}

onMounted(() => {
  loadTemplates()
})
</script>

<style lang="less" scoped>
.salary-template {
  .template-card {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }
  }
}
</style>