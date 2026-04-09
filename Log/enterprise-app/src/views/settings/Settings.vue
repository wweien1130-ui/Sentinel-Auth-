<template>
  <div class="settings">
    <el-card class="settings-card">
      <template #header>
        <div class="card-header">
          <span>企业设置</span>
        </div>
      </template>
      <div class="settings-content">
        <el-form :model="settingsForm" :rules="rules" ref="settingsFormRef" label-width="150px">
          <el-form-item label="企业名称" prop="companyName">
            <el-input v-model="settingsForm.companyName" placeholder="请输入企业名称" />
          </el-form-item>
          <el-form-item label="企业编码" prop="companyCode">
            <el-input v-model="settingsForm.companyCode" placeholder="请输入企业编码" />
          </el-form-item>
          <el-form-item label="联系人" prop="contactName">
            <el-input v-model="settingsForm.contactName" placeholder="请输入联系人" />
          </el-form-item>
          <el-form-item label="联系电话" prop="contactPhone">
            <el-input v-model="settingsForm.contactPhone" placeholder="请输入联系电话" />
          </el-form-item>
          <el-form-item label="企业地址" prop="address">
            <el-input v-model="settingsForm.address" type="textarea" placeholder="请输入企业地址" />
          </el-form-item>
          <el-form-item label="企业简介" prop="description">
            <el-input v-model="settingsForm.description" type="textarea" placeholder="请输入企业简介" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="saveSettings">保存设置</el-button>
          </el-form-item>
        </el-form>
      </div>
    </el-card>

    <el-card class="advanced-settings-card">
      <template #header>
        <div class="card-header">
          <span>高级设置</span>
        </div>
      </template>
      <div class="advanced-settings-content">
        <el-collapse>
          <el-collapse-item title="系统设置">
            <el-form :model="systemSettings" label-width="150px">
              <el-form-item label="系统名称">
                <el-input v-model="systemSettings.systemName" placeholder="请输入系统名称" />
              </el-form-item>
              <el-form-item label="系统版本">
                <el-input v-model="systemSettings.systemVersion" placeholder="请输入系统版本" disabled />
              </el-form-item>
              <el-form-item label="是否开启审计日志">
                <el-switch v-model="systemSettings.auditLogEnabled" />
              </el-form-item>
            </el-form>
          </el-collapse-item>
          <el-collapse-item title="通知设置">
            <el-form :model="notificationSettings" label-width="150px">
              <el-form-item label="邮件通知">
                <el-switch v-model="notificationSettings.emailEnabled" />
              </el-form-item>
              <el-form-item label="短信通知">
                <el-switch v-model="notificationSettings.smsEnabled" />
              </el-form-item>
              <el-form-item label="通知邮箱">
                <el-input v-model="notificationSettings.email" placeholder="请输入通知邮箱" />
              </el-form-item>
            </el-form>
          </el-collapse-item>
        </el-collapse>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getAllCompanySettings, setCompanySettings } from '@/api/settings-api'

const orgId = ref<number>(1)

const settingsFormRef = ref()
const settingsForm = ref({
  companyName: '',
  companyCode: '',
  contactName: '',
  contactPhone: '',
  address: '',
  description: ''
})

const rules = {
  companyName: [{ required: true, message: '请输入企业名称', trigger: 'blur' }],
  companyCode: [{ required: true, message: '请输入企业编码', trigger: 'blur' }],
  contactName: [{ required: true, message: '请输入联系人', trigger: 'blur' }],
  contactPhone: [{ required: true, message: '请输入联系电话', trigger: 'blur' }]
}

const systemSettings = ref({
  systemName: '企业管理系统',
  systemVersion: '1.0.0',
  auditLogEnabled: true
})

const notificationSettings = ref({
  emailEnabled: true,
  smsEnabled: false,
  email: 'admin@example.com'
})

const loadSettings = async () => {
  try {
    const res = await getAllCompanySettings(orgId.value)
    if (res.code === 200 && res.data) {
      const data = res.data
      settingsForm.value = {
        companyName: data.companyName || '',
        companyCode: data.companyCode || '',
        contactName: data.contactName || '',
        contactPhone: data.contactPhone || '',
        address: data.address || '',
        description: data.description || ''
      }
      if (data.systemName) systemSettings.value.systemName = data.systemName
      if (data.auditLogEnabled) systemSettings.value.auditLogEnabled = data.auditLogEnabled === 'true'
      if (data.emailEnabled) notificationSettings.value.emailEnabled = data.emailEnabled === 'true'
      if (data.smsEnabled) notificationSettings.value.smsEnabled = data.smsEnabled === 'true'
      if (data.email) notificationSettings.value.email = data.email
    }
  } catch (error) {
    console.error('加载企业设置失败:', error)
  }
}

const saveSettings = async () => {
  if (!settingsFormRef.value) return
  
  await settingsFormRef.value.validate(async (valid: boolean) => {
    if (valid) {
      try {
        await setCompanySettings(orgId.value, 'companyName', settingsForm.value.companyName)
        await setCompanySettings(orgId.value, 'companyCode', settingsForm.value.companyCode)
        await setCompanySettings(orgId.value, 'contactName', settingsForm.value.contactName)
        await setCompanySettings(orgId.value, 'contactPhone', settingsForm.value.contactPhone)
        await setCompanySettings(orgId.value, 'address', settingsForm.value.address)
        await setCompanySettings(orgId.value, 'description', settingsForm.value.description)
        ElMessage.success('设置保存成功')
      } catch (error) {
        ElMessage.error('保存失败，请重试')
      }
    }
  })
}

onMounted(() => {
  loadSettings()
})
</script>

<style lang="less" scoped>
.settings {
  .settings-card {
    margin-bottom: 20px;
  }

  .advanced-settings-card {
    .advanced-settings-content {
      .el-collapse {
        margin-top: 20px;

        .el-collapse-item__content {
          padding-bottom: 20px;
        }
      }
    }
  }
}
</style>