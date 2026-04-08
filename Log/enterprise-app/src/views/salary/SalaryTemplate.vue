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
          <el-table-column prop="templateName" label="模板名称" width="180" />
          <el-table-column prop="description" label="模板描述" />
          <el-table-column prop="baseSalary" label="基本工资" width="120" />
          <el-table-column prop="allowance" label="津贴" width="100" />
          <el-table-column prop="status" label="状态" width="100">
            <template #default="scope">
              <el-tag :type="scope.row.status ? 'success' : 'danger'">
                {{ scope.row.status ? '启用' : '禁用' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="150" fixed="right">
            <template #default="scope">
              <el-button size="small" @click="openEditTemplateDialog(scope.row)">编辑</el-button>
              <el-button size="small" type="danger" @click="deleteTemplate(scope.row.id)">删除</el-button>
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
      <el-form :model="templateForm" :rules="rules" ref="templateFormRef" label-width="120px">
        <el-form-item label="模板名称" prop="templateName">
          <el-input v-model="templateForm.templateName" placeholder="请输入模板名称" />
        </el-form-item>
        <el-form-item label="模板描述" prop="description">
          <el-input v-model="templateForm.description" type="textarea" placeholder="请输入模板描述" />
        </el-form-item>
        <el-form-item label="基本工资" prop="baseSalary">
          <el-input v-model.number="templateForm.baseSalary" type="number" placeholder="请输入基本工资" />
        </el-form-item>
        <el-form-item label="津贴" prop="allowance">
          <el-input v-model.number="templateForm.allowance" type="number" placeholder="请输入津贴" />
        </el-form-item>
        <el-form-item label="绩效系数" prop="performanceCoefficient">
          <el-input v-model.number="templateForm.performanceCoefficient" type="number" placeholder="请输入绩效系数" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="templateForm.status" />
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
import { ElMessage } from 'element-plus'

const templates = ref([
  {
    id: 1,
    templateName: '普通员工模板',
    description: '适用于普通员工的工资模板',
    baseSalary: 5000,
    allowance: 1000,
    performanceCoefficient: 1.0,
    status: true
  },
  {
    id: 2,
    templateName: '管理人员模板',
    description: '适用于管理人员的工资模板',
    baseSalary: 8000,
    allowance: 2000,
    performanceCoefficient: 1.2,
    status: true
  },
  {
    id: 3,
    templateName: '技术人员模板',
    description: '适用于技术人员的工资模板',
    baseSalary: 10000,
    allowance: 3000,
    performanceCoefficient: 1.5,
    status: true
  }
])

const dialogVisible = ref(false)
const dialogType = ref('add')
const templateFormRef = ref()
const templateForm = ref({
  id: 0,
  templateName: '',
  description: '',
  baseSalary: 0,
  allowance: 0,
  performanceCoefficient: 1.0,
  status: true
})

const rules = {
  templateName: [{ required: true, message: '请输入模板名称', trigger: 'blur' }],
  baseSalary: [{ required: true, message: '请输入基本工资', trigger: 'blur' }]
}

const openAddTemplateDialog = () => {
  dialogType.value = 'add'
  templateForm.value = {
    id: 0,
    templateName: '',
    description: '',
    baseSalary: 0,
    allowance: 0,
    performanceCoefficient: 1.0,
    status: true
  }
  dialogVisible.value = true
}

const openEditTemplateDialog = (row: any) => {
  dialogType.value = 'edit'
  templateForm.value = { ...row }
  dialogVisible.value = true
}

const saveTemplate = async () => {
  if (!templateFormRef.value) return
  
  await templateFormRef.value.validate(async (valid: boolean) => {
    if (valid) {
      try {
        if (dialogType.value === 'add') {
          // 调用添加模板API
          // const response = await addSalaryTemplate(templateForm.value)
          // if (response.code === 200) {
            templates.value.push({ ...templateForm.value, id: Date.now() })
            ElMessage.success('添加成功')
          // } else {
          //   ElMessage.error('添加失败，请重试')
          // }
        } else {
          // 调用更新模板API
          // const response = await updateSalaryTemplate(templateForm.value)
          // if (response.code === 200) {
            const index = templates.value.findIndex(t => t.id === templateForm.value.id)
            if (index !== -1) {
              templates.value[index] = { ...templateForm.value }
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

const deleteTemplate = (id: number) => {
  // 调用删除模板API
  // const response = await deleteSalaryTemplate(id)
  // if (response.code === 200) {
    templates.value = templates.value.filter(t => t.id !== id)
    ElMessage.success('删除成功')
  // } else {
  //   ElMessage.error('删除失败，请重试')
  // }
}

onMounted(() => {
  // 加载工资模板
  // loadSalaryTemplates()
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
