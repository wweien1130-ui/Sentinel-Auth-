<template>
  <div class="attendance-rule">
    <el-card class="rule-card">
      <template #header>
        <div class="card-header">
          <span>考勤规则管理</span>
          <el-button type="primary" @click="openAddRuleDialog">添加规则</el-button>
        </div>
      </template>
      <div class="rule-content">
        <el-table :data="rules" style="width: 100%">
          <el-table-column prop="workStartTime" label="上班时间" width="120" />
          <el-table-column prop="workEndTime" label="下班时间" width="120" />
          <el-table-column prop="lateTolerance" label="迟到容忍(分钟)" width="140" />
          <el-table-column prop="earlyLeaveTolerance" label="早退容忍(分钟)" width="150" />
          <el-table-column prop="overtimeStartTime" label="加班开始时间" width="130" />
          <el-table-column prop="isActive" label="状态" width="100">
            <template #default="scope">
              <el-tag :type="scope.row.isActive === 1 ? 'success' : 'danger'">
                {{ scope.row.isActive === 1 ? '启用' : '禁用' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="200" fixed="right">
            <template #default="scope">
              <el-button size="small" @click="openEditRuleDialog(scope.row)">编辑</el-button>
              <el-button size="small" type="success" @click="activateRule(scope.row)" :disabled="scope.row.isActive === 1">激活</el-button>
              <el-button size="small" type="danger" @click="deleteRule(scope.row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </el-card>

    <!-- 添加/编辑规则对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogType === 'add' ? '添加考勤规则' : '编辑考勤规则'"
      width="500px"
    >
      <el-form :model="ruleForm" :rules="rulesForm" ref="ruleFormRef" label-width="140px">
        <el-form-item label="上班时间" prop="workStartTime">
          <el-input v-model="ruleForm.workStartTime" placeholder="如: 09:00:00" />
        </el-form-item>
        <el-form-item label="下班时间" prop="workEndTime">
          <el-input v-model="ruleForm.workEndTime" placeholder="如: 18:00:00" />
        </el-form-item>
        <el-form-item label="迟到容忍(分钟)" prop="lateTolerance">
          <el-input-number v-model="ruleForm.lateTolerance" :min="0" />
        </el-form-item>
        <el-form-item label="早退容忍(分钟)" prop="earlyLeaveTolerance">
          <el-input-number v-model="ruleForm.earlyLeaveTolerance" :min="0" />
        </el-form-item>
        <el-form-item label="加班开始时间" prop="overtimeStartTime">
          <el-input v-model="ruleForm.overtimeStartTime" placeholder="如: 20:00:00" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="ruleForm.isActive" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="saveRule">保存</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getAttendanceRuleList, saveAttendanceRule, activateAttendanceRule, deleteAttendanceRule } from '@/api/attendance-rule-api'

const rules = ref([])
const orgId = ref<number>(1)

const dialogVisible = ref(false)
const dialogType = ref('add')
const ruleFormRef = ref()
const ruleForm = ref({
  ruleId: 0,
  orgId: 1,
  workStartTime: '',
  workEndTime: '',
  lateTolerance: 0,
  earlyLeaveTolerance: 0,
  overtimeStartTime: '',
  isActive: 1
})

const rulesForm = {
  workStartTime: [{ required: true, message: '请输入上班时间', trigger: 'blur' }],
  workEndTime: [{ required: true, message: '请输入下班时间', trigger: 'blur' }]
}

const loadRules = async () => {
  try {
    const res = await getAttendanceRuleList(orgId.value)
    rules.value = res.data || []
  } catch (error) {
    console.error('加载考勤规则失败:', error)
  }
}

const getRuleTypeText = (type: string) => {
  const typeMap: Record<string, string> = {
    'LATE': '迟到规则',
    'EARLY_LEAVE': '早退规则',
    'ABSENT': '旷工规则',
    'OVERTIME': '加班规则'
  }
  return typeMap[type] || type
}

const openAddRuleDialog = () => {
  dialogType.value = 'add'
  ruleForm.value = {
    ruleId: 0,
    orgId: orgId.value,
    workStartTime: '',
    workEndTime: '',
    lateTolerance: 0,
    earlyLeaveTolerance: 0,
    overtimeStartTime: '',
    isActive: 1
  }
  dialogVisible.value = true
}

const openEditRuleDialog = (row: any) => {
  dialogType.value = 'edit'
  ruleForm.value = { 
    ruleId: row.ruleId,
    orgId: row.orgId,
    workStartTime: row.workStartTime || '',
    workEndTime: row.workEndTime || '',
    lateTolerance: row.lateTolerance || 0,
    earlyLeaveTolerance: row.earlyLeaveTolerance || 0,
    overtimeStartTime: row.overtimeStartTime || '',
    isActive: row.isActive
  }
  dialogVisible.value = true
}

const saveRule = async () => {
  if (!ruleFormRef.value) return
  
  await ruleFormRef.value.validate(async (valid: boolean) => {
    if (valid) {
      try {
        const res = await saveAttendanceRule(ruleForm.value)
        if (res.code === 200) {
          ElMessage.success(dialogType.value === 'add' ? '添加成功' : '更新成功')
          dialogVisible.value = false
          loadRules()
        }
      } catch (error) {
        ElMessage.error('操作失败，请重试')
      }
    }
  })
}

const activateRule = async (row: any) => {
  try {
    const res = await activateAttendanceRule(row.ruleId)
    if (res.code === 200) {
      ElMessage.success('激活成功')
      loadRules()
    }
  } catch (error) {
    ElMessage.error('激活失败，请重试')
  }
}

const deleteRule = async (row: any) => {
  try {
    await ElMessageBox.confirm('确定要删除这条考勤规则吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const res = await deleteAttendanceRule(row.ruleId)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      loadRules()
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败，请重试')
    }
  }
}

onMounted(() => {
  loadRules()
})
</script>

<style lang="less" scoped>
.attendance-rule {
  .rule-card {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }
  }
}
</style>