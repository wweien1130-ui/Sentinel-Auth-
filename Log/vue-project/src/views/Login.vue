<template>
  <div class="login-container">
    <div class="login-form">
      <div class="login-header">
        <h2>管理员登录</h2>
      </div>
      <el-form ref="loginFormRef" :model="loginForm" :rules="loginRules" class="login-content">
        <el-form-item prop="username">
          <el-input
            v-model="loginForm.username"
            prefix-icon="User"
            placeholder="请输入用户名"
            size="large"
          />
        </el-form-item>

        <el-form-item prop="password">
          <el-input
            v-model="loginForm.password"
            type="password"
            prefix-icon="Lock"
            placeholder="请输入密码"
            show-password
            size="large"
          />
        </el-form-item>

        <el-form-item prop="CAPTCHA" class="captcha-item">
          <el-input
            v-model="loginForm.CAPTCHA"
            type="text"
            prefix-icon="Verification"
            placeholder="请输入验证码"
            size="large"
          >
            <template #append>
              <img
                :src="captchaUrl"
                @click="refreshCaptcha"
                class="captcha-image"
                alt="验证码"
                v-loading="captchaLoading"
              />
            </template>
          </el-input>
        </el-form-item>

        <el-form-item>
          <el-button
            type="primary"
            @click="handleLogin"
            :loading="loading"
            size="large"
            class="login-button"
          >
            登录
          </el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { commonApi } from '@/api/Common-api'
import { loginApi } from '@/api/Login-api'
// import { saveLocalStorage } from '@/utils/utils'
// import Constants from '@/utils/constants'
import { useUserStore } from '@/stores/userStore'

// 路由实例
const router = useRouter()
const userStore = useUserStore()

// 表单引用
const loginFormRef = ref()

// 登录表单数据
const loginForm = reactive({
  username: '',
  password: '',
  CAPTCHA: '',
  captchaId: '',
})

// 登录按钮加载状态
const loading = ref(false)

// 验证码相关状态
const captchaUrl = ref('')
const captchaLoading = ref(false)

// 登录验证规则
const loginRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度在3-20个字符', trigger: 'blur' },
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6个字符', trigger: 'blur' },
  ],
  CAPTCHA: [{ required: true, message: '请输入验证码', trigger: 'change' }],
}

// 获取验证码
const getCaptcha = async () => {
  try {
    captchaLoading.value = true
    // 调用后端验证码接口
    const response = await commonApi.getCaptcha() as any


    if (response.code === 200 && response.data) {
      loginForm.captchaId = response.data.captureId
      // 直接使用后端返回的 base64 图片
      captchaUrl.value = response.data.captureImage
    } else {
      ElMessage.error('获取验证码失败')
    }
  } catch (error) {
    console.error('获取验证码失败:', error)
    ElMessage.error('获取验证码失败')
  } finally {
    captchaLoading.value = false
  }
}

// 刷新验证码
const refreshCaptcha = () => {
  getCaptcha()
}

// 登录处理函数
const handleLogin = async () => {
  if (!loginFormRef.value) return

  try {
    // 验证表单
    const valid = await loginFormRef.value.validate()
    if (!valid) {
      ElMessage.error('请填写正确的登录信息')
      return
    }

    // 设置加载状态
    loading.value = true

    // 模拟登录请求
    // console.log('登录信息:', loginForm)

    // 这里应该是真实的登录API调用
    // const response = await loginApi.login(loginForm)
    // 调用真实登录API
    const response = await loginApi.login({
      username: loginForm.username,
      userpwd: loginForm.password,  // 注意：后端DTO中字段名为userpwd
      captureId: loginForm.captchaId,
      captcha: loginForm.CAPTCHA
    }) as any

    // 模拟登录成功
    // setTimeout(() => {
    if (response.code === 200 && response.data) {

      // 使用Pinia store保存用户信息（包含token、权限、角色等）
      userStore.setUser({
        token: response.data.token,
        username: response.data.username,
        userId: response.data.userId,
        permissions: response.data.permissions || [],
        roles: response.data.roles || []
      })


      loading.value = false
      ElMessage.success('登录成功')

      // 跳转到首页
      router.push('/index')
    } else {
      throw new Error(response.message || '登录失败')
    }
  } catch (error:any) {
    console.error('登录失败:', error)
    loading.value = false
    ElMessage.error(error.message || '登录失败，请检查用户名和密码')
    // 登录失败时刷新验证码
    refreshCaptcha()
  }
}

// 组件挂载时获取验证码
onMounted(() => {
  getCaptcha()
})
</script>

<style lang="less" scoped>
@import '../styles/Login.less';

.captcha-item {
  .captcha-image {
    width: 120px;
    height: 40px;
    cursor: pointer;
    border-radius: 4px;
    margin-left: 10px;
  }
}
</style>
