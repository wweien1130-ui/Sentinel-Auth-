<template>
  <div class="leave">
    <el-card class="apply-card">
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
            <el-date-picker v-model="leaveForm.startDate" type="date" placeholder="选择开始日期" />
          </el-form-item>
          <el-form-item label="结束日期" prop="endDate">
            <el-date-picker v-model="leaveForm.endDate" type="date" placeholder="选择结束日期" />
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

    <el-card class="my-leave-card">
      <template #header>
        <div class="card-header">
          <span>我的请假记录</span>
          <div class="header-actions">
            <el-select v-model="leaveStatus" placeholder="筛选状态">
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
          <el-table-column prop="approvalOpinion" label="审批意见" />
        </el-table>
      </div>
    </el-card>

    <el-card class="approval-card" v-if="hasApprovalPermission">
      <template #header>
        <div class="card-header">
          <span>待审批请假</span>
        </div>
      </template>
      <div class="approval-list">
        <el-table :data="approvalList" style="width: 100%">
          <el-table-column prop="userName" label="申请人" width="120" />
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
          <el-table-column label="操作" width="150">
            <template #default="scope">
              <el-button type="primary" size="small" @click="handleApprove(scope.row, '已批准')">批准</el-button>
              <el-button type="danger" size="small" @click="handleApprove(scope.row, '已拒绝')">拒绝</el-button>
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

const leaveFormRef = ref()
const leaveForm = ref({
  leaveType: '',
  startDate: '',
  endDate: '',
  reason: ''
})

const rules = {
  leaveType: [{ required: true, message: '请选择请假类型', trigger: 'blur' }],
  startDate: [{ required: true, message: '请选择开始日期', trigger: 'blur' }],
  endDate: [{ required: true, message: '请选择结束日期', trigger: 'blur' }],
  reason: [{ required: true, message: '请输入请假原因', trigger: 'blur' }]
}

const leaveStatus = ref('')
const myLeaveList = ref([])
const approvalList = ref([])
const hasApprovalPermission = ref(true) // 模拟有审批权限

const handleSubmit = async () => {
  if (!leaveFormRef.value) return
  
  await leaveFormRef.value.validate(async (valid: boolean) => {
    if (valid) {
      try {
        // 调用提交请假申请API
        // const response = await submitLeaveApplication(leaveForm.value)
        // if (response.code === 200) {
          ElMessage.success('请假申请提交成功')
          leaveForm.value = {
            leaveType: '',
            startDate: '',
            endDate: '',
            reason: ''
          }
          getMyLeaveList()
        // } else {
        //   ElMessage.error('提交失败，请重试')
        // }
      } catch (error) {
        ElMessage.error('提交失败，请重试')
      }
    }
  })
}

const getMyLeaveList = async () => {
  try {
    // 调用API获取我的请假记录
    // const response = await getUserLeaveApplications(leaveStatus.value)
    // if (response.code === 200) {
    //   myLeaveList.value = response.data
    // }
    
    // 模拟数据
    myLeaveList.value = [
      { id: 1, leaveType: '事假', startDate: '2026-04-10', endDate: '2026-04-12', reason: '家中有事', status: '待审批', approvalOpinion: '' },
      { id: 2, leaveType: '病假', startDate: '2026-03-20', endDate: '2026-03-22', reason: '感冒发烧', status: '已批准', approvalOpinion: '同意' },
      { id: 3, leaveType: '年假', startDate: '2026-02-01', endDate: '2026-02-05', reason: '春节回家', status: '已批准', approvalOpinion: '同意' }
    ]
  } catch (error) {
    ElMessage.error('获取请假记录失败')
  }
}

const getApprovalList = async () => {
  try {
    // 调用API获取待审批列表
    // const response = await getApprovalLeaveApplications()
    // if (response.code === 200) {
    //   approvalList.value = response.data
    // }
    
    // 模拟数据
    approvalList.value = [
      { id: 4, userName: '张三', leaveType: '事假', startDate: '2026-04-15', endDate: '2026-04-16', reason: '家中有事' },
      { id: 5, userName: '李四', leaveType: '病假', startDate: '2026-04-18', endDate: '2026-04-19', reason: '身体不适' }
    ]
  } catch (error) {
    ElMessage.error('获取待审批列表失败')
  }
}

const handleApprove = async (row: any, status: string) => {
  ElMessageBox.prompt('请输入审批意见', '审批', {
    confirmButtonText: '确定',
    cancelButtonText: '取消'
  }).then(async ( { value } ) => {
    try {
      // 调用审批API
      // const response = await approveLeaveApplication(row.id, status, value)
      // if (response.code === 200) {
        ElMessage.success('审批成功')
        getApprovalList()
      // } else {
      //   ElMessage.error('审批失败，请重试')
      // }
    } catch (error) {
      ElMessage.error('审批失败，请重试')
    }
  }).catch(() => {
    // 取消操作
  })
}

const formatDate = (dateString: string) => {
  const date = new Date(dateString)
  return date.toLocaleDateString('zh-CN')
}

const getStatusType = (status: string) => {
  switch (status) {
    case '待审批':
      return 'warning'
    case '已批准':
      return 'success'
    case '已拒绝':
      return 'danger'
    default:
      return 'info'
  }
}

onMounted(() => {
  getMyLeaveList()
  if (hasApprovalPermission.value) {
    getApprovalList()
  }
})
</script>

<style lang="less" scoped>
.leave {
  .apply-card {
    margin-bottom: 20px;
  }

  .my-leave-card {
    margin-bottom: 20px;

    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }
  }

  .approval-card {
    .el-table {
      .el-button {
        margin-right: 5px;
      }
    }
  }
}
</style>
