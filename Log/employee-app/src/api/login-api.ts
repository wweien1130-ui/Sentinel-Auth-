import request from './request'

interface LoginParams {
  username: string
  userpwd: string
  captcha: string
  captureId: string
}

export const login = (params: LoginParams) => {
  return request.post('/login', params)
}

export const logout = () => {
  return request.post('/logout')
}
