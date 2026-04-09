<template>
  <div class="leave">
    <!-- 普通员工：显示提交请假申请表单 -->
    <el-card class="apply-card" v-if="!isDepartmentHead">
      <template #header>
        <div class="card-header">
          <span>提交请假申请</span>
        </div>
      </template>
      <div class="apply-content">
        <el-form :model="leaveForm" :rules="rules" ref="leaveFormRef" label-width="100px">
          <el-form-item label="请假类型" prop="leaveType">
            <el-select v-model="leaveForm.leaveType" placeholder="请选择请假类型">
              <el-option label="事假" value="事假" />
              <el-option label="病假" value="病假" />
              <el-option label="年假" value="年假" />
              <el-option label="调休" value="调休" />
            </el-select>
          </el-form-item>
          <el-form-item label="开始日期" prop="startDate">
            <el-date-picker v-model="leaveForm.startDate" type="date" placeholder="选择开始日期" value-format="YYYY-MM-DD" />
          </el-form-item>
          <el-form-item label="结束日期" prop="endDate">
            <el-date-picker v-model="leaveForm.endDate" type="date" placeholder="选择结束日期" value-format="YYYY-MM-DD" />
          </el-form-item>
          <el-form-item label="请假原因" prop="reason">
            <el-input v-model="leaveForm.reason" type="textarea" placeholder="请输入请假原因" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSubmit">提交申请</el-button>
          </el-form-item>
        </el-form>
      </div>
    </el-card>

    <!-- 部门负责人提示 -->
    <el-card class="apply-card" v-if="isDepartmentHead">
      <template #header>
        <div class="card-header">
          <span>部门请假审批</span>
        </div>
      </template>
      <div class="apply-content">
        <el-alert
          title="您是部门负责人，可以审批本部门所有员工的请假申请"
          type="info"
          :closable="false"
          show-icon
        />
      </div>
    </el-card>

    <!-- 请假记录（普通员工显示自己的，部门负责人显示部门所有人的） -->
    <el-card class="my-leave-card">
      <template #header>
        <div class="card-header">
          <span>{{ isDepartmentHead ? '部门员工请假记录' : '我的请假记录' }}</span>
          <div class="header-actions">
            <el-select v-model="leaveStatus" placeholder="筛选状态" @change="handleStatusChange">
              <el-option label="全部" value="" />
              <el-option label="待审批" value="待审批" />
              <el-option label="已批准" value="已批准" />
              <el-option label="已拒绝" value="已拒绝" />
            </el-select>
          </div>
        </div>
      </template>
      <div class="leave-list">
        <el-table :data="myLeaveList" style="width: 100%">
          <el-table-column v-if="isDepartmentHead" prop="userName" label="申请人" width="120" />
          <el-table-column prop="leaveType" label="请假类型" width="120" />
          <el-table-column prop="startDate" label="开始日期" width="120">
            <template #default="scope">
              {{ formatDate(scope.row.startDate) }}
            </template>
          </el-table-column>
          <el-table-column prop="endDate" label="结束日期" width="120">
            <template #default="scope">
              {{ formatDate(scope.row.endDate) }}
            </template>
          </el-table-column>
          <el-table-column prop="reason" label="请假原因" />
          <el-table-column prop="status" label="状态" width="100">
            <template #default="scope">
              <el-tag :type="getStatusType(scope.row.status)">{{ scope.row.status }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="approvalOpinion" label="审批意见" width="150" />
          <el-table-column v-if="isDepartmentHead" label="操作" width="180" fixed="right">
            <template #default="scope">
              <el-button 
                v-if="scope.row.status === '待审批'" 
                type="primary" 
                size="small" 
                @click="handleApprove(scope.row, '已批准')"
              >批准</el-button>
              <el-button 
                v-if="scope.row.status === '待审批'" 
                type="danger" 
                size="small" 
                @click="handleApprove(scope.row, '已拒绝')"
              >拒绝</el-button>
              <span v-if="scope.row.status !== '待审批'" style="color: #999;">-</span>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  getCurrentUser, 
  submitLeaveApplication, 
  getUserLeaveApplications, 
  getDepartmentLeaveApplications,
  approveLeaveApplication 
} from '@/api/leave-api'

const isDepartmentHead = ref(false)
const currentUserId = ref<number>(0)
const departmentId = ref<number>(0)

const leaveFormRef = ref()
const leaveForm = ref({
  leaveType: '',
  startDate: '',
  endDate: '',
  reason: ''
})

const rules = {
  leaveType: [{ required: true, message: '请选择请假类型', trigger: 'change' }],
  startDate: [{ required: true, message: '请选择开始日期', trigger: 'change' }],
  endDate: [{ required: true, message: '请选择结束日期', trigger: 'change' }],
  reason: [{ required: true, message: '请输入请假原因', trigger: 'blur' }]
}

const leaveStatus = ref('')
const myLeaveList = ref<any[]>([])

const getCurrentUserInfo = async () => {
  try {
    console.log('获取当前用户信息...')
    const response = await getCurrentUser()
    console.log('用户信息响应:', response)
    if (response.code === 200 && response.data) {
      const user = response.data
      currentUserId.value = user.id
      departmentId.value = user.departmentId
      isDepartmentHead.value = user.isAdmin === 1 || user.isAdmin === '1'
      console.log('用户信息:', { 
        id: user.id, 
        isAdmin: user.isAdmin, 
        departmentId: user.departmentId,
        isDepartmentHead: isDepartmentHead.value 
      })
    } else {
      console.error('获取用户信息失败:', response.message)
    }
  } catch (error: any) {
    console.error('获取用户信息失败:', error)
  }
}

const handleSubmit = async () => {
  if (!leaveFormRef.value) return
  
  await leaveFormRef.value.validate(async (valid: boolean) => {
    if (valid) {
      try {
        const response = await submitLeaveApplication(leaveForm.value)
        if (response.code === 200) {
          ElMessage.success('请假申请提交成功')
          leaveForm.value = {
            leaveType: '',
            startDate: '',
            endDate: '',
            reason: ''
          }
          loadLeaveList()
        } else {
          ElMessage.error('提交失败，请重试')
        }
      } catch (error) {
        ElMessage.error('提交失败，请重试')
      }
    }
  })
}

const loadLeaveList = async () => {
  try {
    let response
    const statusParam = leaveStatus.value || undefined
    if (isDepartmentHead.value) {
      console.log('获取部门请假列表, isDepartmentHead:', isDepartmentHead.value, 'status:', statusParam)
      response = await getDepartmentLeaveApplications(statusParam)
    } else {
      console.log('获取个人请假列表, status:', statusParam)
      response = await getUserLeaveApplications(statusParam)
    }
    console.log('请假列表响应:', response)
    
    if (response.code === 200) {
      myLeaveList.value = response.data || []
    } else {
      ElMessage.error(response.message || '获取请假记录失败')
    }
  } catch (error: any) {
    console.error('获取请假记录失败:', error)
    ElMessage.error('获取请假记录失败: ' + (error.message || ''))
  }
}

const handleStatusChange = () => {
  loadLeaveList()
}

const handleApprove = async (row: any, status: string) => {
  const statusText = status === '已批准' ? '批准' : '拒绝'
  
  try {
    const { value } = await ElMessageBox.prompt('请输入审批意见（可选）', `审批 - ${statusText}`, {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      inputPlaceholder: '请输入审批意见（可选）'
    })
    
    const response = await approveLeaveApplication(row.applicationId, status, value || '')
    if (response.code === 200) {
      ElMessage.success(`${statusText}成功`)
      loadLeaveList()
    } else {
      ElMessage.error(`${statusText}失败，请重试`)
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(`${statusText}失败，请重试`)
    }
  }
}

const formatDate = (date: string) => {
  if (!date) return '-'
  return date
}

const getStatusType = (status: string) => {
  switch (status) {
    case '待审批': return 'warning'
    case '已批准': return 'success'
    case '已拒绝': return 'danger'
    default: return 'info'
  }
}

onMounted(async () => {
  await getCurrentUserInfo()
  await loadLeaveList()
})
</script>

<style lang="less" scoped>
.leave {
  padding: 20px;
}

.apply-card {
  margin-bottom: 20px;
}

.apply-content {
  padding: 20px;
}

.my-leave-card {
  margin-bottom: 20px;
  
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
}

.leave-list {
  padding: 20px;
}
</style>