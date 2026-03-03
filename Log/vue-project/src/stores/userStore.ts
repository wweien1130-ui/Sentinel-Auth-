import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import {
  getLocalStorage,
  saveLocalStorage,
  // clearLocalStorage,
  getSessionStorage,
  saveSessionStorage
  
} from '@/utils/utils.ts'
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
    // const storedUsername = getLocalStorage('currentUsername')
    // const storedToken = getLocalStorage(Constants.TOKEN_STORAGE_KEY)
    // 优先使用sessionStorage，确保不同浏览器窗口隔离
    const storedUsername = getSessionStorage('currentUsername') || getLocalStorage('currentUsername')
    const storedToken = getSessionStorage(Constants.TOKEN_STORAGE_KEY) || getLocalStorage(Constants.TOKEN_STORAGE_KEY)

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

    // 优先保存到sessionStorage，确保不同浏览器窗口token隔离
    saveSessionStorage('currentUsername', username)
    saveSessionStorage(Constants.TOKEN_STORAGE_KEY, userToken)

    // 同时保存到localStorage作为备份
    saveLocalStorage('currentUsername', username)
    saveLocalStorage(Constants.TOKEN_STORAGE_KEY, userToken)
  }

  // 清除用户信息（退出登录）
  const clearUser = () => {
    currentUser.value = ''
    token.value = ''

    // 只清除当前窗口的sessionStorage，不影响其他窗口
    sessionStorage.removeItem('currentUsername')
    sessionStorage.removeItem(Constants.TOKEN_STORAGE_KEY)

    // 可选：是否清除localStorage
    // localStorage.removeItem('currentUsername')
    // localStorage.removeItem(Constants.TOKEN_STORAGE_KEY)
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
