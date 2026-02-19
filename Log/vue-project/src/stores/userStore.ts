import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { getLocalStorage, saveLocalStorage, clearLocalStorage } from '@/utils/utils.ts'
import Constants from '@/utils/constants.ts'

export const useUserStore = defineStore('user', () => {
  // 状态
  const currentUser = ref('')
  const token = ref('')

  // 计算属性
  const isLoggedIn = computed(() => !!token.value)//!!是将任意值转换为布尔值
  const getUserInfo = computed(() => currentUser.value)

  // 初始化用户信息
  const initUser = () => {
    const storedUsername = getLocalStorage('currentUsername')
    const storedToken = getLocalStorage(Constants.TOKEN_STORAGE_KEY)

    if (storedUsername) {
      currentUser.value = storedUsername
    }
    if (storedToken) {
      token.value = storedToken
    }
  }

  // 设置用户信息
  const setUser = (username: string, userToken: string) => {
    currentUser.value = username
    token.value = userToken

    // 持久化到localStorage
    saveLocalStorage('currentUsername', username)
    saveLocalStorage(Constants.TOKEN_STORAGE_KEY, userToken)
  }

  // 清除用户信息（退出登录）
  const clearUser = () => {
    currentUser.value = ''
    token.value = ''

    // 清除localStorage
    clearLocalStorage()
    localStorage.removeItem('currentUsername')
  }

  // 获取token（用于API请求）
  const getToken = () => token.value

  return {
    // 状态
    currentUser,
    token,

    // 计算属性
    isLoggedIn,
    getUserInfo,

    // 方法
    initUser,
    setUser,
    clearUser,
    getToken
  }
})
