<template>
  <div class="system-backup-container">
    <div class="page-header">
      <h2>数据备份</h2>
      <p>系统数据备份与恢复管理</p>
    </div>

    <el-card class="backup-card">
      <template #header>
        <div class="card-header">
          <span>备份管理</span>
        </div>
      </template>

      <div class="backup-actions">
        <el-button type="primary" @click="handleBackup" :loading="backupLoading">
          <el-icon><Document /></el-icon>
          立即备份
        </el-button>
        <el-button @click="handleClean" :loading="cleanLoading">
          <el-icon><Delete /></el-icon>
          清理备份
        </el-button>
      </div>

      <div class="backup-list">
        <el-table :data="backupList" style="width: 100%">
          <el-table-column prop="fileName" label="备份文件名" width="200" />
          <el-table-column prop="backupTime" label="备份时间" width="180" />
          <el-table-column prop="fileSize" label="文件大小" width="100" />
          <el-table-column prop="backupType" label="备份类型" width="100" />
          <el-table-column label="操作" width="150">
            <template #default="scope">
              <el-button type="primary" size="small" @click="handleRestore(scope.row)">
                恢复
              </el-button>
              <el-button type="danger" size="small" @click="handleDelete(scope.row)">
                删除
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </el-card>

    <el-card class="backup-card">
      <template #header>
        <div class="card-header">
          <span>备份设置</span>
        </div>
      </template>

      <el-form :model="backupSettings" :rules="backupRules" ref="backupSettingsRef" label-width="120px">
        <el-form-item label="自动备份" prop="autoBackup">
          <el-switch v-model="backupSettings.autoBackup" />
        </el-form-item>

        <el-form-item label="备份周期" prop="backupCycle">
          <el-select v-model="backupSettings.backupCycle">
            <el-option label="每天" value="daily" />
            <el-option label="每周" value="weekly" />
            <el-option label="每月" value="monthly" />
          </el-select>
        </el-form-item>

        <el-form-item label="保留备份数" prop="keepBackups">
          <el-input-number
            v-model="backupSettings.keepBackups"
            :min="1"
            :max="100"
            placeholder="请输入保留备份数"
          />
        </el-form-item>

        <el-form-item label="备份路径" prop="backupPath">
          <el-input
            v-model="backupSettings.backupPath"
            placeholder="请输入备份路径"
          />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="handleSaveSettings" :loading="settingsLoading">
            保存设置
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Document, Delete } from '@element-plus/icons-vue'
import { systemApi } from '@/api/system-api'

// 备份列表 - 确保这个变量被定义
const backupList = ref([])

// 备份设置
const backupSettings = reactive({
  autoBackup: true,
  backupCycle: 'daily',
  keepBackups: 7,
  backupPath: './backups'
})

// 加载状态
const backupLoading = ref(false)
const cleanLoading = ref(false)
const settingsLoading = ref(false)

// 表单引用
const backupSettingsRef = ref()

// 验证规则
const backupRules = {
  backupCycle: [
    { required: true, message: '请选择备份周期', trigger: 'blur' }
  ],
  keepBackups: [
    { required: true, message: '请输入保留备份数', trigger: 'blur' }
  ],
  backupPath: [
    { required: true, message: '请输入备份路径', trigger: 'blur' }
  ]
}

// 立即备份
const handleBackup = async () => {
  try {
    backupLoading.value = true

    // 获取当前备份设置
    const backupSetting = {
      autoBackup: backupSettings.autoBackup,
      backupCycle: backupSettings.backupCycle,
      keepBackups: backupSettings.keepBackups,
      backupPath: backupSettings.backupPath
    }

    console.log('执行备份操作，参数:', backupSetting)

    // 调用后端API
    const response = await systemApi.createBackup(backupSetting)
    console.log('备份响应:', response)

    ElMessage.success(response.message || '备份成功')

    // 重新加载备份列表
    loadBackupList()
  } catch (error) {
    console.error('备份失败:', error)
    ElMessage.error('备份失败: ' + (error as Error).message)
  } finally {
    backupLoading.value = false
  }
}

// 清理备份
const handleClean = async () => {
  try {
    cleanLoading.value = true

    // 模拟清理操作
    console.log('执行清理操作')

    // 实际项目中这里应该调用后端API
    // await systemApi.cleanBackups()

    ElMessage.success('清理成功')

    // 重新加载备份列表
    loadBackupList()
  } catch (error) {
    ElMessage.error('清理失败')
  } finally {
    cleanLoading.value = false
  }
}

// 恢复备份
const handleRestore = (backup: any) => {
  ElMessageBox.confirm(
    `确定要恢复备份 ${backup.fileName} 吗？这将覆盖当前数据！`,
    '警告',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      // 模拟恢复操作
      console.log('执行恢复操作:', backup.fileName)

      // 实际项目中这里应该调用后端API
      // await systemApi.restoreBackup(backup.fileName)

      ElMessage.success('恢复成功')
    } catch (error) {
      ElMessage.error('恢复失败')
    }
  }).catch(() => {
    // 用户取消操作
  })
}

// 删除备份
const handleDelete = (backup: any) => {
  ElMessageBox.confirm(
    `确定要删除备份 ${backup.fileName} 吗？`,
    '警告',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      // 模拟删除操作
      console.log('执行删除操作:', backup.fileName)

      // 实际项目中这里应该调用后端API
      await systemApi.deleteBackup(backup.fileName)

      ElMessage.success('删除成功')

      // 从列表中移除
      const index = backupList.value.findIndex(item => item.fileName === backup.fileName)
      if (index !== -1) {
        backupList.value.splice(index, 1)
      }
    } catch (error) {
      ElMessage.error('删除失败')
    }
  }).catch(() => {
    // 用户取消操作
  })
}

// 保存设置
const handleSaveSettings = async () => {
  const valid = await backupSettingsRef.value?.validate()
  if (!valid) return

  try {
    settingsLoading.value = true

    // 调用后端API
    console.log('保存备份设置:', backupSettings)
    await systemApi.saveBackupSettings(backupSettings)

    ElMessage.success('设置保存成功')
  } catch (error) {
    ElMessage.error('设置保存失败')
  } finally {
    settingsLoading.value = false
  }
}

// 加载备份列表
const loadBackupList = async () => {
  try {
    // 模拟加载操作
    console.log('加载备份列表')

    // 实际项目中这里应该调用后端API
    const response = await systemApi.getBackupList()
    console.log('后端返回数据:', response)  // 添加调试日志
    backupList.value = response.data || []
    console.log('备份列表数据:', backupList.value)  // 添加调试日志
  } catch (error) {
    console.error('加载备份列表失败:', error)  // 添加错误详情
    ElMessage.error('加载备份列表失败: ' + (error as Error).message)
  }
}

// 加载设置
const loadSettings = async () => {
  try {
    // 模拟加载操作
    console.log('加载备份设置')

    // 实际项目中这里应该调用后端API
    const response = await systemApi.getBackupSettings()
    if (response.data.data) {
      Object.assign(backupSettings, response.data.data)
    }
  } catch (error) {
    ElMessage.error('加载设置失败')
  }
}

// 组件挂载时加载数据
onMounted(() => {
  loadBackupList()
  loadSettings()
})
</script>

<style scoped lang="less">
.system-backup-container {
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

.backup-card {
  margin-bottom: 20px;

  .card-header {
    font-weight: 600;
    font-size: 14px;
  }

  .backup-actions {
    margin-bottom: 20px;
    display: flex;
    gap: 10px;
  }

  .backup-list {
    margin-top: 20px;
  }
}

@media (max-width: 768px) {
  .system-backup-container {
    padding: 10px;
  }

  .backup-actions {
    flex-direction: column;
  }
}
</style>
