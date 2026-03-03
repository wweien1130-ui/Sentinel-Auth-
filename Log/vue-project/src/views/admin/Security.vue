<template>
  <div class="security-container">
    <div class="security-header">
      <h2>安全设置</h2>
      <p>管理您的账户安全设置和登录信息</p>
    </div>

    <div class="security-content">
      <!-- 密码修改卡片 -->
      <el-card class="security-card">
        <template #header>
          <div class="card-header">
            <span>修改密码</span>
          </div>
        </template>

        <el-form :model="passwordForm" :rules="passwordRules" ref="passwordFormRef" label-width="120px">
          <el-form-item label="当前密码" prop="oldPassword">
            <el-input
              v-model="passwordForm.oldPassword"
              type="password"
              placeholder="请输入当前密码"
              show-password
            />
          </el-form-item>

          <el-form-item label="新密码" prop="newPassword">
            <el-input
              v-model="passwordForm.newPassword"
              type="password"
              placeholder="请输入新密码"
              show-password
            />
          </el-form-item>

          <el-form-item label="确认新密码" prop="confirmPassword">
            <el-input
              v-model="passwordForm.confirmPassword"
              type="password"
              placeholder="请再次输入新密码"
              show-password
            />
          </el-form-item>

          <el-form-item>
            <el-button type="primary" @click="handleChangePassword" :loading="passwordLoading">
              修改密码
            </el-button>
          </el-form-item>
        </el-form>
      </el-card>

      <!-- 安全设置卡片 -->
      <el-card class="security-card">
        <template #header>
          <div class="card-header">
            <span>安全设置</span>
          </div>
        </template>

        <div class="security-settings">
          <div class="setting-item">
            <span class="setting-label">邮箱验证</span>
            <el-switch
              v-model="securitySettings.emailVerification"
              @change="handleEmailVerificationChange"
            />
            <span class="setting-desc">启用后，重要操作需要邮箱验证</span>
          </div>

          <div class="setting-item">
            <span class="setting-label">登录提醒</span>
            <el-switch
              v-model="securitySettings.loginAlert"
              @change="handleLoginAlertChange"
            />
            <span class="setting-desc">新设备登录时发送提醒</span>
          </div>

          <div class="setting-item">
            <span class="setting-label">会话超时</span>
            <el-select v-model="securitySettings.sessionTimeout" @change="handleSessionTimeoutChange">
              <el-option label="30分钟" value="30" />
              <el-option label="1小时" value="60" />
              <el-option label="2小时" value="120" />
              <el-option label="4小时" value="240" />
            </el-select>
            <span class="setting-desc">设置自动登出时间</span>
          </div>
        </div>
      </el-card>

      <!-- 登录设备管理 -->
      <el-card class="security-card">
        <template #header>
          <div class="card-header">
            <span>登录设备管理</span>
          </div>
        </template>

        <el-table :data="loginDevices" style="width: 100%">
          <el-table-column prop="device" label="设备" />
          <el-table-column prop="location" label="位置" />
          <el-table-column prop="loginTime" label="登录时间" />
          <el-table-column prop="status" label="状态" />
          <el-table-column label="操作">
            <template #default="scope">
              <el-button
                v-if="scope.row.status === '在线'"
                type="danger"
                size="small"
                @click="handleForceLogout(scope.row)"
              >
                强制下线
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-card>

      <!-- 安全日志 -->
      <el-card class="security-card">
        <template #header>
          <div class="card-header">
            <span>安全日志</span>
            <el-button type="primary" size="small" @click="loadSecurityLogs">刷新</el-button>
          </div>
        </template>

        <el-table :data="securityLogs" style="width: 100%">
          <el-table-column prop="time" label="时间" width="180" />
          <el-table-column prop="action" label="操作" />
          <el-table-column prop="ip" label="IP地址" width="120" />
          <el-table-column prop="result" label="结果" width="80">
            <template #default="scope">
              <el-tag :type="scope.row.result === '成功' ? 'success' : 'danger'">
                {{ scope.row.result }}
              </el-tag>
            </template>
          </el-table-column>
        </el-table>

        <div class="pagination-container">
          <el-pagination
            v-model:current-page="logPage.current"
            v-model:page-size="logPage.size"
            :page-sizes="[10, 20, 50]"
            :total="logPage.total"
            layout="total, sizes, prev, pager, next, jumper"
            @size-change="handleSizeChange"
            @current-change="handleCurrentChange"
          />
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
// import { securityApi } from '@/api/admin-api'
import {securityApi} from "@/api/security-api.ts";

// 密码表单
const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const passwordFormRef = ref()
const passwordLoading = ref(false)

// 密码验证规则
const validateConfirmPassword = (rule: any, value: string, callback: any) => {
  if (value !== passwordForm.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const passwordRules = {
  oldPassword: [
    { required: true, message: '请输入当前密码', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

// 安全设置
const securitySettings = reactive({
  emailVerification: false,
  loginAlert: true,
  sessionTimeout: '60'
})

// 登录设备数据
const loginDevices = ref([
  {
    device: 'Windows Chrome',
    location: '北京',
    loginTime: '2024-01-15 10:30:25',
    status: '在线'
  },
  {
    device: 'Mac Safari',
    location: '上海',
    loginTime: '2024-01-14 15:20:10',
    status: '离线'
  }
])

// 安全日志数据
const securityLogs = ref([])
const logPage = reactive({
  current: 1,
  size: 10,
  total: 0
})

// 修改密码
const handleChangePassword = async () => {
  if (!passwordFormRef.value) return

  const valid = await passwordFormRef.value.validate()
  if (!valid) return

  passwordLoading.value = true
  try {
    await securityApi.changePassword({
      oldPassword: passwordForm.oldPassword,
      newPassword: passwordForm.newPassword
    })

    ElMessage.success('密码修改成功')
    // 清空表单
    Object.assign(passwordForm, {
      oldPassword: '',
      newPassword: '',
      confirmPassword: ''
    })
  } catch (error) {
    ElMessage.error('密码修改失败')
  } finally {
    passwordLoading.value = false
  }
}

// 安全设置变更处理
const handleEmailVerificationChange = async (value: boolean) => {
  try {
    await securityApi.updateSecuritySettings({
      emailVerification: value
    })
    ElMessage.success('设置已更新')
  } catch (error) {
    ElMessage.error('设置更新失败')
  }
}

const handleLoginAlertChange = async (value: boolean) => {
  try {
    await securityApi.updateSecuritySettings({
      loginAlert: value
    })
    ElMessage.success('设置已更新')
  } catch (error) {
    ElMessage.error('设置更新失败')
  }
}

const handleSessionTimeoutChange = async (value: string) => {
  try {
    await securityApi.updateSecuritySettings({
      sessionTimeout: value
    })
    ElMessage.success('设置已更新')
  } catch (error) {
    ElMessage.error('设置更新失败')
  }
}

// 强制下线
const handleForceLogout = async (device: any) => {
  try {
    await ElMessageBox.confirm(
      `确定要强制下线设备 ${device.device} 吗？`,
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    await securityApi.forceLogout(device.token)
    ElMessage.success('设备已强制下线')
    // 刷新设备列表
    loadSecurityInfo()
  } catch (error) {
    // 用户取消操作
  }
}

// 加载安全信息
const loadSecurityInfo = async () => {
  try {
    const response = await securityApi.getSecurityInfo()
    Object.assign(securitySettings, response.data.settings)
    loginDevices.value = response.data.devices
  } catch (error) {
    ElMessage.error('加载安全信息失败')
  }
}

// 加载安全日志
const loadSecurityLogs = async () => {
  try {
    const response = await securityApi.getLoginLogs(logPage.current, logPage.size)
    securityLogs.value = response.data.records
    logPage.total = response.data.total
  } catch (error) {
    ElMessage.error('加载安全日志失败')
  }
}

// 分页处理
const handleSizeChange = (size: number) => {
  logPage.size = size
  logPage.current = 1
  loadSecurityLogs()
}

const handleCurrentChange = (current: number) => {
  logPage.current = current
  loadSecurityLogs()
}

// 组件挂载时加载数据
onMounted(() => {
  loadSecurityInfo()
  loadSecurityLogs()
})
</script>

<style scoped lang="less">
.security-container {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.security-header {
  margin-bottom: 30px;

  h2 {
    margin: 0 0 10px 0;
    color: #303133;
  }

  p {
    margin: 0;
    color: #909399;
    font-size: 14px;
  }
}

.security-content {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.security-card {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    font-weight: 600;
  }
}

.security-settings {
  .setting-item {
    display: flex;
    align-items: center;
    margin-bottom: 20px;

    .setting-label {
      width: 100px;
      font-weight: 500;
    }

    .setting-desc {
      margin-left: 15px;
      color: #909399;
      font-size: 14px;
    }

    .el-select {
      width: 120px;
    }
  }
}

.pagination-container {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}

@media (max-width: 768px) {
  .security-container {
    padding: 10px;
  }

  .security-settings .setting-item {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }
}
</style>
