<template>
  <div class="login-container">
    <div class="login-form">
      <h2>员工端登录</h2>
      <el-form :model="loginForm" :rules="rules" ref="loginFormRef" label-width="80px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="loginForm.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="密码" prop="userpwd">
          <el-input v-model="loginForm.userpwd" type="userpwd" placeholder="请输入密码" show-userpwd />
        </el-form-item>
        <el-form-item label="验证码" prop="captcha">
          <el-row :gutter="10">
            <el-col :span="16">
              <el-input v-model="loginForm.captcha" placeholder="请输入验证码" />
            </el-col>
            <el-col :span="8">
              <div class="captcha-img" @click="refreshCaptcha">
                <img :src="captchaUrl" alt="验证码" />
              </div>
            </el-col>
          </el-row>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleLogin" style="width: 100%">登录</el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { login } from '../api/login-api'

const router = useRouter()
const loginFormRef = ref()
const captchaUrl = ref('')

const loginForm = reactive({
  username: '',
  userpwd: '',
  captcha: '',
  captureId: ''
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  userpwd: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  captcha: [{ required: true, message: '请输入验证码', trigger: 'blur' }]
}

const refreshCaptcha = async () => {
  // 生成新的验证码
  try {
    const response = await fetch('/api/common/getKaptcha')
    const data = await response.json()
    if (data.code === 200) {
      captchaUrl.value = data.data.captureImage
      loginForm.captureId = data.data.captureId
    }
  } catch (error) {
    console.error('获取验证码失败:', error)
  }
}

const handleLogin = async () => {
  if (!loginFormRef.value) return
  
  await loginFormRef.value.validate(async (valid: boolean) => {
    if (valid) {
      try {
        const response = await login(loginForm)

        if (response.code === 200) {
          localStorage.setItem('token', response.data)
          ElMessage.success('登录成功')
          router.push('/home/dashboard')
        } else {
          ElMessage.error(response.message)
          refreshCaptcha()
        }
      } catch (error) {
        ElMessage.error('登录失败，请重试')
      }
    }
  })
}

// 初始化验证码
refreshCaptcha()
</script>

<style lang="less" scoped>
.login-container {
  width: 100vw;
  height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);

  .login-form {
    width: 400px;
    padding: 40px;
    background: white;
    border-radius: 10px;
    box-shadow: 0 10px 30px rgba(0, 0, 0, 0.1);

    h2 {
      text-align: center;
      margin-bottom: 30px;
      color: #333;
    }

    .captcha-img {
      cursor: pointer;
      img {
        width: 100%;
        height: 40px;
        border-radius: 4px;
      }
    }
  }
}
</style>
