<template>
  <div class="add-user-container">
    <div class="page-header">
      <h2>新增用户</h2>
      <p>添加新的系统用户</p>
    </div>

    <div class="form-content">
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="120px"
        style="max-width: 800px"
      >
        <el-form-item label="用户名" prop="username">
          <el-input
            v-model="formData.username"
            placeholder="请输入用户名（3-20 个字符）"
            style="width: 400px"
          />
        </el-form-item>

        <el-form-item label="密码" prop="userpwd">
          <el-input
            v-model="formData.userpwd"
            type="password"
            placeholder="请输入密码（至少 6 位）"
            show-password
            style="width: 400px"
          />
        </el-form-item>

        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input
            v-model="formData.confirmPassword"
            type="password"
            placeholder="请再次输入密码"
            show-password
            style="width: 400px"
          />
        </el-form-item>

        <el-form-item label="姓名" prop="name">
          <el-input
            v-model="formData.name"
            placeholder="请输入姓名"
            style="width: 400px"
          />
        </el-form-item>

        <el-form-item label="性别" prop="sex">
          <el-radio-group v-model="formData.sex">
            <el-radio label="男">男</el-radio>
            <el-radio label="女">女</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="电话" prop="tel">
          <el-input
            v-model="formData.tel"
            placeholder="请输入手机号码"
            maxlength="11"
            style="width: 400px"
          />
        </el-form-item>

        <el-form-item label="头像" prop="headurl">
          <el-upload
            class="avatar-uploader"
            :action="uploadAction"
            :show-file-list="false"
            :http-request="customUpload"
            :on-success="handleAvatarSuccess"
            :before-upload="beforeAvatarUpload"
            accept="image/jpeg,image/png"
          >
            <img
              v-if="formData.headurl"
              :src="formData.headurl"
              class="avatar"
            />
            <el-icon v-else class="avatar-uploader-icon">
              <Plus />
            </el-icon>
          </el-upload>
          <div style="margin-top: 10px; font-size: 12px; color: #999">
            支持 JPG、PNG 格式，大小不超过 2MB
          </div>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="handleSubmit" :loading="submitLoading">
            立即创建
          </el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { userApi } from '@/api/user-api'
import type { UploadProps } from 'element-plus'
import type { UploadAjaxError } from 'element-plus/es/components/upload/src/ajax'

const router = useRouter()
const formRef = ref<FormInstance>()
const submitLoading = ref(false)
const uploadAction = ref('/myAPI/admin/uploadAvatar')
let pendingFile: File | null = null

// 表单数据
const formData = reactive({
  username: '',
  userpwd: '',
  confirmPassword: '',
  name: '',
  sex: '男',
  tel: '',
  headurl: ''
})

// 表单验证规则
const formRules: FormRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度在 3 到 20 个字符', trigger: 'blur' }
  ],
  userpwd: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于 6 个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== formData.userpwd) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ],
  name: [
    { required: true, message: '请输入姓名', trigger: 'blur' }
  ],
  sex: [
    { required: true, message: '请选择性别', trigger: 'change' }
  ],
  tel: [
    { required: true, message: '请输入电话', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码', trigger: 'blur' }
  ]
}

// 自定义上传方法
const customUpload: UploadProps['httpRequest'] = async (options) => {
  try {
    pendingFile = options.file as File
    const previewUrl = URL.createObjectURL(pendingFile)
    formData.headurl = previewUrl
    options.onSuccess?.(previewUrl)
    ElMessage.success('头像已选择，将在提交时上传')
  } catch (error) {
    options.onError?.(error as UploadAjaxError)
    ElMessage.error('选择头像失败')
  }
}

// 上传前验证
const beforeAvatarUpload: UploadProps['beforeUpload'] = (file) => {
  const isImage = file.type === 'image/jpeg' || file.type === 'image/png'
  const isLt2M = file.size / 1024 / 1024 < 2

  if (!isImage) {
    ElMessage.error('头像图片只能是 JPG 或 PNG 格式!')
  }
  if (!isLt2M) {
    ElMessage.error('头像图片大小不能超过 2MB!')
  }

  return isImage && isLt2M
}

// 上传成功处理
const handleAvatarSuccess: UploadProps['onSuccess'] = (response, uploadFile) => {
  // 已在 customUpload 中处理
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (!valid) return

    try {
      submitLoading.value = true

      const params = {
        username: formData.username,
        userpwd: formData.userpwd,
        name: formData.name,
        sex: formData.sex,
        tel: formData.tel,
        headurl: formData.headurl
      }

      await userApi.add(params, pendingFile || undefined)
      ElMessage.success('用户创建成功')
      
      // 跳转到用户列表
      setTimeout(() => {
        router.push('/user/list')
      }, 1000)
    } catch (error) {
      ElMessage.error('创建用户失败')
      console.error(error)
    } finally {
      submitLoading.value = false
    }
  })
}

// 重置表单
const handleReset = () => {
  if (!formRef.value) return
  formRef.value.resetFields()
  pendingFile = null
}
</script>

<style scoped>
.add-user-container {
  padding: 20px;
}

.page-header {
  margin-bottom: 20px;
}

.page-header h2 {
  margin: 0 0 10px 0;
  font-size: 24px;
  color: #303133;
}

.page-header p {
  margin: 0;
  color: #909399;
  font-size: 14px;
}

.form-content {
  background: #fff;
  padding: 30px;
  border-radius: 4px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.avatar-uploader {
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: var(--el-transition-duration-fast);
  width: 150px;
  height: 150px;
}

.avatar-uploader:hover {
  border-color: var(--el-color-primary);
}

.avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 150px;
  height: 150px;
  text-align: center;
  line-height: 150px;
}

.avatar {
  width: 150px;
  height: 150px;
  display: block;
  object-fit: cover;
}
</style>
