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
    return post(`/users/list?pageNum=${pageNum}&pageSize=${pageSize}`, params)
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
    return post('users/addWithAvatar', formData)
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
    return post('users/updateWithAvatar', formData)
  },

  /**
   * 删除用户
   * @param id 用户 ID
   * @returns R<>
   */
  delete: (id: any) => {
    return del(`users/delete/${id}`, {})
  },

  /**
   * 批量删除用户
   * @param ids 用户 ID 数组
   * @returns R<>
   */
  batchDelete: (ids: number[]) => {
    return del('users/batchDelete', ids)
  },

  /**
   * 根据id查询用户对应角色
   * @param userId 用户 ID
   * @returns R<List<role>>
   */
  queryUserRoles: (userId: number) => {
    return get(`users/queryUserRoles/${userId}`, {})
  },


  /**
   * 分配用户对应的角色
   * @param userId 用户 ID
   * @param roleIds 角色 ID 数组
   * @returns R<>
   */
  assignRoles: (userId: number, roleIds: number[]) => {
    return post(`users/assignRoles/${userId}`, roleIds)
  },

  /**
   * 获取用户统计数据
   * @returns R<UserStatisticsDTO>
   */
  getUserStatistics: () => {
    return get('users/statistics', {})
  }

}
