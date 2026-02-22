// src/api/Upload-api.ts

import request from '@/utils/request'
import type { AxiosPromise } from 'axios'

// const Axios =
// 上传文件到阿里云OSS
export function uploadFile(file: File): AxiosPromise<string> {
  const formData = new FormData()
  formData.append('file', file)

  return request({
    url: '/upload',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

// 上传头像（编辑用户时使用，直接上传到OSS）
export function uploadAvatar(file: File): AxiosPromise<string> {
  const formData = new FormData()
  formData.append('file', file)

  // 使用 FormData 时，不要手动设置 Content-Type，让浏览器自动添加 boundary
  return request({
    url: '/admin/uploadAvatar',
    method: 'post',
    data: formData
  })
}

// 上传头像与用户信息一起提交
export function addWithAvatar(admin: any, file: File): AxiosPromise<number> {
  const formData = new FormData()
  formData.append('admin', new Blob([JSON.stringify(admin)], { type: 'application/json' }))
  if (file) {
    formData.append('file', file)
  }

  return request({
    url: '/admin/addWithAvatar',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}
