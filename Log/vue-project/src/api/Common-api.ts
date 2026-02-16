import { get, post, del } from '@/utils/request'

export const commonApi = {
  /**
   * 添加管理员
   * @param param
   * @returns
   * **/
  getCaptcha:()=>{
    return get('/common/getKaptcha',{})
  },






}
