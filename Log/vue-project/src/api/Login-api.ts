import { post } from '@/utils/request'

export const loginApi = {
  /**
   * 管理员登录
   * @param param 登录参数
   * @returns
   * **/
  login: (param: {
    username: string,
    userpwd: string,  // 注意：后端DTO中字段名为userpwd，不是password
    captureId: string,
    captcha: string
  }) => {
    return post('/login', param)  // 注意：后端接口路径是 /login/Login
  }}
