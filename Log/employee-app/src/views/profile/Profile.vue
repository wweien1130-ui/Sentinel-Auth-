<template>
  <div class="profile">
    <el-card class="profile-card">
      <template #header>
        <div class="card-header">
          <span>个人信息</span>
        </div>
      </template>
      <div class="profile-content">
        <div class="profile-avatar">
          <el-avatar size="100">
            <img src="https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=professional%20avatar%20portrait&image_size=square" alt="头像" />
          </el-avatar>
          <h3>{{ userInfo.name }}</h3>
          <p>{{ userInfo.position }}</p>
        </div>
        <div class="profile-details">
          <el-descriptions :column="2" border>
            <el-descriptions-item label="工号">
              {{ userInfo.employeeId }}
            </el-descriptions-item>
            <el-descriptions-item label="部门">
              {{ userInfo.department }}
            </el-descriptions-item>
            <el-descriptions-item label="邮箱">
              {{ userInfo.email }}
            </el-descriptions-item>
            <el-descriptions-item label="手机号">
              {{ userInfo.phone }}
            </el-descriptions-item>
            <el-descriptions-item label="入职日期">
              {{ userInfo.joinDate }}
            </el-descriptions-item>
            <el-descriptions-item label="工作年限">
              {{ userInfo.workYears }}年
            </el-descriptions-item>
          </el-descriptions>
        </div>
      </div>
    </el-card>

    <el-card class="settings-card">
      <template #header>
        <div class="card-header">
          <span>账户设置</span>
        </div>
      </template>
      <div class="settings-content">
        <el-collapse>
          <el-collapse-item title="修改密码">
            <el-form :model="passwordForm" :rules="passwordRules" ref="passwordFormRef" label-width="100px">
              <el-form-item label="原密码" prop="oldPassword">
                <el-input v-model="passwordForm.oldPassword" type="password" placeholder="请输入原密码" show-password />
              </el-form-item>
              <el-form-item label="新密码" prop="newPassword">
                <el-input v-model="passwordForm.newPassword" type="password" placeholder="请输入新密码" show-password />
              </el-form-item>
              <el-form-item label="确认密码" prop="confirmPassword">
                <el-input v-model="passwordForm.confirmPassword" type="password" placeholder="请确认新密码" show-password />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="changePassword">修改密码</el-button>
              </el-form-item>
            </el-form>
          </el-collapse-item>
          <el-collapse-item title="联系方式">
            <el-form :model="contactForm" :rules="contactRules" ref="contactFormRef" label-width="100px">
              <el-form-item label="邮箱" prop="email">
                <el-input v-model="contactForm.email" placeholder="请输入邮箱" />
              </el-form-item>
              <el-form-item label="手机号" prop="phone">
                <el-input v-model="contactForm.phone" placeholder="请输入手机号" />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="updateContact">更新联系方式</el-button>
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
import { getUserProfile, changePasswordAPI, updateContactInfo } from '@/api/profile-api'

const userInfo = ref({
  name: '',
  employeeId: '',
  department: '',
  position: '',
  email: '',
  phone: '',
  joinDate: '',
  workYears: 0
})

const passwordFormRef = ref()
const passwordForm = ref({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const passwordRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [{ required: true, message: '请输入新密码', trigger: 'blur' }],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    {
      validator: (rule: any, value: any, callback: any) => {
        if (value !== passwordForm.value.newPassword) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

const contactFormRef = ref()
const contactForm = ref({
  email: '',
  phone: ''
})

const contactRules = {
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号格式', trigger: 'blur' }
  ]
}

const changePassword = async () => {
  if (!passwordFormRef.value) return
  
  await passwordFormRef.value.validate(async (valid: boolean) => {
    if (valid) {
      try {
        // 调用修改密码API
        const response = await changePasswordAPI(passwordForm.value)
        if (response.code === 200) {
          ElMessage.success('密码修改成功')
          passwordForm.value = {
            oldPassword: '',
            newPassword: '',
            confirmPassword: ''
          }
        } else {
          ElMessage.error('修改失败，请重试')
        }
      } catch (error) {
        ElMessage.error('修改失败，请重试')
      }
    }
  })
}

const updateContact = async () => {
  if (!contactFormRef.value) return
  
  await contactFormRef.value.validate(async (valid: boolean) => {
    if (valid) {
      try {
        // 调用更新联系方式API
        const response = await updateContactInfo(contactForm.value)
        if (response.code === 200) {
          ElMessage.success('联系方式更新成功')
          userInfo.value.email = contactForm.value.email
          userInfo.value.phone = contactForm.value.phone
        } else {
          ElMessage.error('更新失败，请重试')
        }
      } catch (error) {
        ElMessage.error('更新失败，请重试')
      }
    }
  })
}

onMounted(async () => {
  // 获取用户信息
  try {
    const profileRes = await getUserProfile()
    if (profileRes.code === 200 && profileRes.data) {
      userInfo.value = {
        name: profileRes.data.name || '',
        employeeId: profileRes.data.employeeId || '',
        department: profileRes.data.department || '',
        position: profileRes.data.position || '',
        email: profileRes.data.email || '',
        phone: profileRes.data.tel || profileRes.data.phone || '',
        joinDate: profileRes.data.createAt || '',
        workYears: 0
      }
      contactForm.value.email = userInfo.value.email
      contactForm.value.phone = userInfo.value.phone
    }
  } catch (error) {
    console.error('获取用户信息失败:', error)
  }
})
</script>

<style lang="less" scoped>
.profile {
  .profile-card {
    margin-bottom: 20px;

    .profile-content {
      .profile-avatar {
        text-align: center;
        margin-bottom: 30px;

        h3 {
          margin: 10px 0 5px 0;
          color: #333;
        }

        p {
          margin: 0;
          color: #999;
        }
      }
    }
  }

  .settings-card {
    .settings-content {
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