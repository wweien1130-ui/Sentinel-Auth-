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
          <el-table-column prop="ruleName" label="规则名称" width="180" />
          <el-table-column prop="ruleType" label="规则类型" width="120">
            <template #default="scope">
              {{ getRuleTypeText(scope.row.ruleType) }}
            </template>
          </el-table-column>
          <el-table-column prop="description" label="规则描述" />
          <el-table-column prop="status" label="状态" width="100">
            <template #default="scope">
              <el-tag :type="scope.row.status ? 'success' : 'danger'">
                {{ scope.row.status ? '启用' : '禁用' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="150" fixed="right">
            <template #default="scope">
              <el-button size="small" @click="openEditRuleDialog(scope.row)">编辑</el-button>
              <el-button size="small" type="danger" @click="deleteRule(scope.row.id)">删除</el-button>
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
      <el-form :model="ruleForm" :rules="rules" ref="ruleFormRef" label-width="120px">
        <el-form-item label="规则名称" prop="ruleName">
          <el-input v-model="ruleForm.ruleName" placeholder="请输入规则名称" />
        </el-form-item>
        <el-form-item label="规则类型" prop="ruleType">
          <el-select v-model="ruleForm.ruleType" placeholder="请选择规则类型">
            <el-option label="迟到规则" value="LATE" />
            <el-option label="早退规则" value="EARLY_LEAVE" />
            <el-option label="旷工规则" value="ABSENT" />
            <el-option label="加班规则" value="OVERTIME" />
          </el-select>
        </el-form-item>
        <el-form-item label="规则描述" prop="description">
          <el-input v-model="ruleForm.description" type="textarea" placeholder="请输入规则描述" />
        </el-form-item>
        <el-form-item label="规则详情" prop="ruleDetail">
          <el-input v-model="ruleForm.ruleDetail" type="textarea" placeholder="请输入规则详情" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="ruleForm.status" />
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
import { ElMessage } from 'element-plus'

const rules = ref([
  {
    id: 1,
    ruleName: '迟到规则',
    ruleType: 'LATE',
    description: '员工迟到的处理规则',
    ruleDetail: '迟到10分钟内扣除10元，迟到30分钟内扣除20元，迟到1小时以上按旷工处理',
    status: true
  },
  {
    id: 2,
    ruleName: '早退规则',
    ruleType: 'EARLY_LEAVE',
    description: '员工早退的处理规则',
    ruleDetail: '早退10分钟内扣除10元，早退30分钟内扣除20元，早退1小时以上按旷工处理',
    status: true
  },
  {
    id: 3,
    ruleName: '旷工规则',
    ruleType: 'ABSENT',
    description: '员工旷工的处理规则',
    ruleDetail: '旷工一天扣除3天工资，连续旷工3天以上视为自动离职',
    status: true
  }
])

const dialogVisible = ref(false)
const dialogType = ref('add')
const ruleFormRef = ref()
const ruleForm = ref({
  id: 0,
  ruleName: '',
  ruleType: '',
  description: '',
  ruleDetail: '',
  status: true
})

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
    id: 0,
    ruleName: '',
    ruleType: '',
    description: '',
    ruleDetail: '',
    status: true
  }
  dialogVisible.value = true
}

const openEditRuleDialog = (row: any) => {
  dialogType.value = 'edit'
  ruleForm.value = { ...row }
  dialogVisible.value = true
}

const saveRule = async () => {
  if (!ruleFormRef.value) return
  
  await ruleFormRef.value.validate(async (valid: boolean) => {
    if (valid) {
      try {
        if (dialogType.value === 'add') {
          // 调用添加规则API
          // const response = await addAttendanceRule(ruleForm.value)
          // if (response.code === 200) {
            rules.value.push({ ...ruleForm.value, id: Date.now() })
            ElMessage.success('添加成功')
          // } else {
          //   ElMessage.error('添加失败，请重试')
          // }
        } else {
          // 调用更新规则API
          // const response = await updateAttendanceRule(ruleForm.value)
          // if (response.code === 200) {
            const index = rules.value.findIndex(r => r.id === ruleForm.value.id)
            if (index !== -1) {
              rules.value[index] = { ...ruleForm.value }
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

const deleteRule = (id: number) => {
  // 调用删除规则API
  // const response = await deleteAttendanceRule(id)
  // if (response.code === 200) {
    rules.value = rules.value.filter(r => r.id !== id)
    ElMessage.success('删除成功')
  // } else {
  //   ElMessage.error('删除失败，请重试')
  // }
}

onMounted(() => {
  // 加载考勤规则
  // loadAttendanceRules()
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
