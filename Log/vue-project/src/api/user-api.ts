import { get, post, del } from '@/utils/request'

export const userApi = {
  /**
   * 获取用户列表（分页查询）
   * @param params 查询条件
   * @param pageNum 页码（前端固定传递）
   * @param pageSize 每页大小（前端固定传递）
   * @returns R<PageInfo<List<users>>>
   */
  queryPageList: (params: any, pageNum: number, pageSize: number) => {
    return post(`/user/list/list?pageNum=${pageNum}&pageSize=${pageSize}`, params)
  },

  /**
   * 新增用户
   * @param params 用户信息
   * @param file 头像文件（可选）
   * @returns R<>
   */
  add: (params: any, file?: File) => {
    const formData = new FormData()
    formData.append('users', JSON.stringify(params))
    if (file) {
      formData.append('file', file)
    }
    return post('user/list/addWithAvatar', formData)
  },

  /**
   * 修改用户
   * @param params 用户信息
   * @param file 头像文件（可选）
   * @returns R<>
   */
  update: (params: any, file?: File) => {
    const formData = new FormData()
    formData.append('users', JSON.stringify(params))
    if (file) {
      formData.append('file', file)
    }
    return post('user/list/updateWithAvatar', formData)
  },

  /**
   * 删除用户
   * @param id 用户 ID
   * @returns R<>
   */
  delete: (id: any) => {
    return del(`user/list/delete/${id}`, {})
  },

  /**
   * 批量删除用户
   * @param ids 用户 ID 数组
   * @returns R<>
   */
  batchDelete: (ids: number[]) => {
    return del('user/list/batchDelete', ids)
  },

  /**
   * 根据id查询用户对应角色
   * @param userId 用户 ID
   * @returns R<List<role>>
   */
  queryUserRoles: (userId: number) => {
    return get(`user/list/queryUserRoles/${userId}`, {})
  },


  /**
   * 分配用户对应的角色
   * @param userId 用户 ID
   * @param roleIds 角色 ID 数组
   * @returns R<>
   */
  assignRoles: (userId: number, roleIds: number[]) => {
    return post(`user/list/assignRoles/${userId}`, roleIds)
  },

  /**
   * 获取用户统计数据
   * @returns R<UserStatisticsDTO>
   */
  getUserStatistics: () => {
    return get('user/list/statistics', {})
  },

  /**
   * 获取当前登录用户信息
   * @returns R<users>
   */
  getCurrentUser: () => {
    return get('user/list/info', {})
  }

}
