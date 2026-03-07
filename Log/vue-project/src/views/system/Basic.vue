<template>
  <div class="system-basic-container">
    <div class="page-header">
      <h2>基础设置</h2>
      <p>系统基础配置管理</p>
    </div>

    <el-card class="basic-settings-card">
      <template #header>
        <div class="card-header">
          <span>系统信息</span>
        </div>
      </template>
      
      <el-form :model="systemForm" :rules="systemRules" ref="systemFormRef" label-width="120px">
        <el-form-item label="系统名称" prop="systemName">
          <el-input 
            v-model="systemForm.systemName" 
            placeholder="请输入系统名称"
            :maxlength="50"
          />
        </el-form-item>
        
        <el-form-item label="系统版本" prop="systemVersion">
          <el-input 
            v-model="systemForm.systemVersion" 
            placeholder="请输入系统版本"
            :maxlength="20"
          />
        </el-form-item>
        
        <el-form-item label="系统描述" prop="systemDescription">
          <el-input 
            v-model="systemForm.systemDescription" 
            type="textarea"
            placeholder="请输入系统描述"
            :rows="3"
            :maxlength="200"
          />
        </el-form-item>
        
        <el-form-item label="版权信息" prop="copyright">
          <el-input 
            v-model="systemForm.copyright" 
            placeholder="请输入版权信息"
            :maxlength="100"
          />
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="basic-settings-card">
      <template #header>
        <div class="card-header">
          <span>邮件设置</span>
        </div>
      </template>
      
      <el-form :model="emailForm" :rules="emailRules" ref="emailFormRef" label-width="120px">
        <el-form-item label="SMTP服务器" prop="smtpServer">
          <el-input 
            v-model="emailForm.smtpServer" 
            placeholder="请输入SMTP服务器地址"
          />
        </el-form-item>
        
        <el-form-item label="SMTP端口" prop="smtpPort">
          <el-input-number 
            v-model="emailForm.smtpPort" 
            :min="1" 
            :max="65535"
            placeholder="请输入SMTP端口"
          />
        </el-form-item>
        
        <el-form-item label="发送邮箱" prop="fromEmail">
          <el-input 
            v-model="emailForm.fromEmail" 
            placeholder="请输入发送邮箱"
          />
        </el-form-item>
        
        <el-form-item label="邮箱密码" prop="emailPassword">
          <el-input 
            v-model="emailForm.emailPassword" 
            type="password"
            placeholder="请输入邮箱密码/授权码"
            show-password
          />
        </el-form-item>
        
        <el-form-item label="启用SSL" prop="sslEnabled">
          <el-switch v-model="emailForm.sslEnabled" />
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="basic-settings-card">
      <template #header>
        <div class="card-header">
          <span>存储设置</span>
        </div>
      </template>
      
      <el-form :model="storageForm" :rules="storageRules" ref="storageFormRef" label-width="120px">
        <el-form-item label="文件存储路径" prop="fileStoragePath">
          <el-input 
            v-model="storageForm.fileStoragePath" 
            placeholder="请输入文件存储路径"
          />
        </el-form-item>
        
        <el-form-item label="文件上传大小限制" prop="maxFileSize">
          <el-input-number 
            v-model="storageForm.maxFileSize" 
            :min="1" 
            :max="1024"
            suffix="MB"
            placeholder="请输入最大文件大小"
          />
        </el-form-item>
        
        <el-form-item label="允许的文件类型" prop="allowedFileTypes">
          <el-input 
            v-model="storageForm.allowedFileTypes" 
            placeholder="请输入允许的文件类型，用逗号分隔"
          />
        </el-form-item>
      </el-form>
    </el-card>

    <div class="action-buttons">
      <el-button type="primary" @click="handleSave" :loading="loading">
        保存设置
      </el-button>
      <el-button @click="handleReset">
        重置
      </el-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { systemApi } from '@/api/system-api'

// 系统信息表单
const systemForm = reactive({
  systemName: '企业级权限管理系统',
  systemVersion: '1.0.0',
  systemDescription: '基于Spring Boot + Vue的企业级权限管理系统',
  copyright: '© 2026 企业级权限管理系统 版权所有'
})

// 邮件设置表单
const emailForm = reactive({
  smtpServer: '',
  smtpPort: 25,
  fromEmail: '',
  emailPassword: '',
  sslEnabled: true
})

// 存储设置表单
const storageForm = reactive({
  fileStoragePath: './uploads',
  maxFileSize: 100,
  allowedFileTypes: 'jpg,png,gif,pdf,doc,docx,xls,xlsx'
})

// 表单引用
const systemFormRef = ref()
const emailFormRef = ref()
const storageFormRef = ref()

// 加载状态
const loading = ref(false)

// 验证规则
const systemRules = {
  systemName: [
    { required: true, message: '请输入系统名称', trigger: 'blur' }
  ],
  systemVersion: [
    { required: true, message: '请输入系统版本', trigger: 'blur' }
  ]
}

const emailRules = {
  smtpServer: [
    { required: true, message: '请输入SMTP服务器地址', trigger: 'blur' }
  ],
  smtpPort: [
    { required: true, message: '请输入SMTP端口', trigger: 'blur' }
  ],
  fromEmail: [
    { required: true, message: '请输入发送邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ]
}

const storageRules = {
  fileStoragePath: [
    { required: true, message: '请输入文件存储路径', trigger: 'blur' }
  ],
  maxFileSize: [
    { required: true, message: '请输入文件上传大小限制', trigger: 'blur' }
  ]
}

// 保存设置
const handleSave = async () => {
  // 验证表单
  const systemValid = await systemFormRef.value?.validate()
  const emailValid = await emailFormRef.value?.validate()
  const storageValid = await storageFormRef.value?.validate()
  
  if (!systemValid || !emailValid || !storageValid) {
    return
  }
  
  loading.value = true
  
  try {
    // 构建保存的数据
    const saveData = {
      system: systemForm,
      email: emailForm,
      storage: storageForm
    }
    
    // 调用后端API
    console.log('保存设置:', saveData)
    await systemApi.saveBasicSettings(saveData)
    
    ElMessage.success('设置保存成功')
  } catch (error) {
    ElMessage.error('设置保存失败')
  } finally {
    loading.value = false
  }
}

// 重置表单
const handleReset = () => {
  systemFormRef.value?.resetFields()
  emailFormRef.value?.resetFields()
  storageFormRef.value?.resetFields()
}

// 加载初始数据
const loadSettings = async () => {
  try {
    // 模拟加载数据
    console.log('加载设置数据')
    
    // 调用后端API
    const response = await systemApi.getBasicSettings()
    if (response.data.data) {
      Object.assign(systemForm, response.data.data.system || {})
      Object.assign(emailForm, response.data.data.email || {})
      Object.assign(storageForm, response.data.data.storage || {})
    }
  } catch (error) {
    ElMessage.error('加载设置失败')
  }
}

// 组件挂载时加载数据
onMounted(() => {
  loadSettings()
})
</script>

<style scoped lang="less">
.system-basic-container {
  padding: 20px;
  max-width: 1000px;
  margin: 0 auto;
}

.page-header {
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

.basic-settings-card {
  margin-bottom: 20px;
  
  .card-header {
    font-weight: 600;
    font-size: 14px;
  }
}

.action-buttons {
  display: flex;
  gap: 10px;
  margin-top: 30px;
}

@media (max-width: 768px) {
  .system-basic-container {
    padding: 10px;
  }
  
  .action-buttons {
    flex-direction: column;
  }
}
</style>