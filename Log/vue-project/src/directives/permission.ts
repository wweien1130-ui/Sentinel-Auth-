import type { Directive, DirectiveBinding } from 'vue'
import { useUserStore } from '@/stores/userStore'

export const vPermission: Directive = {
  mounted(el: HTMLElement, binding: DirectiveBinding<string | string[]>) {
    const userStore = useUserStore()
    const permissions = binding.value

    const hasPermission = (perm: string): boolean => {
      return userStore.permissions.includes(perm)
    }

    const checkPermission = () => {
      if (!permissions) {
        el.style.display = 'none'
        return
      }

      let allowed = false
      if (typeof permissions === 'string') {
        allowed = hasPermission(permissions)
      } else if (Array.isArray(permissions)) {
        allowed = permissions.some(p => hasPermission(p))
      }

      if (!allowed) {
        el.style.display = 'none'
      } else {
        el.style.display = ''
      }
    }

    checkPermission()
  },
  updated(el: HTMLElement, binding: DirectiveBinding<string | string[]>) {
    const userStore = useUserStore()
    const permissions = binding.value

    const hasPermission = (perm: string): boolean => {
      return userStore.permissions.includes(perm)
    }

    const checkPermission = () => {
      if (!permissions) {
        el.style.display = 'none'
        return
      }

      let allowed = false
      if (typeof permissions === 'string') {
        allowed = hasPermission(permissions)
      } else if (Array.isArray(permissions)) {
        allowed = permissions.some(p => hasPermission(p))
      }

      if (!allowed) {
        el.style.display = 'none'
      } else {
        el.style.display = ''
      }
    }

    checkPermission()
  }
}

export const vRole: Directive = {
  mounted(el: HTMLElement, binding: DirectiveBinding<string | string[]>) {
    const userStore = useUserStore()
    const roles = binding.value

    const hasRole = (role: string): boolean => {
      return userStore.roles.includes(role)
    }

    const checkRole = () => {
      if (!roles) {
        el.style.display = 'none'
        return
      }

      let allowed = false
      if (typeof roles === 'string') {
        allowed = hasRole(roles)
      } else if (Array.isArray(roles)) {
        allowed = roles.some(r => hasRole(r))
      }

      if (!allowed) {
        el.style.display = 'none'
      } else {
        el.style.display = ''
      }
    }

    checkRole()
  },
  updated(el: HTMLElement, binding: DirectiveBinding<string | string[]>) {
    const userStore = useUserStore()
    const roles = binding.value

    const hasRole = (role: string): boolean => {
      return userStore.roles.includes(role)
    }

    const checkRole = () => {
      if (!roles) {
        el.style.display = 'none'
        return
      }

      let allowed = false
      if (typeof roles === 'string') {
        allowed = hasRole(roles)
      } else if (Array.isArray(roles)) {
        allowed = roles.some(r => hasRole(r))
      }

      if (!allowed) {
        el.style.display = 'none'
      } else {
        el.style.display = ''
      }
    }

    checkRole()
  }
}
