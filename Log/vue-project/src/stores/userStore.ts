import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import {
  getLocalStorage,
  saveLocalStorage,
  getSessionStorage,
  saveSessionStorage

} from '@/utils/utils.ts'
import Constants from '@/utils/constants.ts'

interface LoginResult {
  token: string
  username: string
  userId: number
  permissions: string[]
  roles: string[]
}

export const useUserStore = defineStore('user', () => {
  const currentUser = ref('')
  const token = ref('')
  const userId = ref<number>(0)
  const permissions = ref<string[]>([])
  const roles = ref<string[]>([])

  const isLoggedIn = computed(() => !!token.value)
  const getUserInfo = computed(() => currentUser.value)

  const initUser = () => {
    const storedUsername = getSessionStorage('currentUsername') || getLocalStorage('currentUsername')
    const storedToken = getSessionStorage(Constants.TOKEN_STORAGE_KEY) || getLocalStorage(Constants.TOKEN_STORAGE_KEY)
    const storedUserId = getSessionStorage('userId') || getLocalStorage('userId')
    const storedPermissions = getSessionStorage('permissions') || getLocalStorage('permissions')
    const storedRoles = getSessionStorage('roles') || getLocalStorage('roles')

    if (storedUsername) {
      currentUser.value = storedUsername
    }
    if (storedToken) {
      token.value = storedToken
    }
    if (storedUserId) {
      userId.value = Number(storedUserId)
    }
    if (storedPermissions) {
      permissions.value = JSON.parse(storedPermissions)
    }
    if (storedRoles) {
      roles.value = JSON.parse(storedRoles)
    }
  }

  const setUser = (loginResult: LoginResult) => {
    currentUser.value = loginResult.username
    token.value = loginResult.token
    userId.value = loginResult.userId
    permissions.value = loginResult.permissions || []
    roles.value = loginResult.roles || []

    saveSessionStorage('currentUsername', loginResult.username)
    saveSessionStorage(Constants.TOKEN_STORAGE_KEY, loginResult.token)
    saveSessionStorage('userId', String(loginResult.userId))
    saveSessionStorage('permissions', JSON.stringify(loginResult.permissions || []))
    saveSessionStorage('roles', JSON.stringify(loginResult.roles || []))

    saveLocalStorage('currentUsername', loginResult.username)
    saveLocalStorage(Constants.TOKEN_STORAGE_KEY, loginResult.token)
    saveLocalStorage('userId', String(loginResult.userId))
    saveLocalStorage('permissions', JSON.stringify(loginResult.permissions || []))
    saveLocalStorage('roles', JSON.stringify(loginResult.roles || []))
  }

  const clearUser = () => {
    currentUser.value = ''
    token.value = ''
    userId.value = 0
    permissions.value = []
    roles.value = []

    sessionStorage.removeItem('currentUsername')
    sessionStorage.removeItem(Constants.TOKEN_STORAGE_KEY)
    sessionStorage.removeItem('userId')
    sessionStorage.removeItem('permissions')
    sessionStorage.removeItem('roles')

    localStorage.removeItem('currentUsername')
    localStorage.removeItem(Constants.TOKEN_STORAGE_KEY)
    localStorage.removeItem('userId')
    localStorage.removeItem('permissions')
    localStorage.removeItem('roles')
  }

  const getToken = () => token.value

  const hasPermission = (permission: string): boolean => {
    return permissions.value.includes(permission)
  }

  const hasAnyPermission = (permissionList: string[]): boolean => {
    return permissionList.some(p => permissions.value.includes(p))
  }

  const hasRole = (role: string): boolean => {
    return roles.value.includes(role)
  }

  return {
    currentUser,
    token,
    userId,
    permissions,
    roles,
    isLoggedIn,
    getUserInfo,
    initUser,
    setUser,
    clearUser,
    getToken,
    hasPermission,
    hasAnyPermission,
    hasRole
  }
})
