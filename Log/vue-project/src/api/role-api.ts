import { get, post, del } from '@/utils/request'

export const roleApi = {
  /**
   * 获取角色列表（分页查询）
   * @param params 查询条件
   * @param pageNum 页码
   * @param pageSize 每页大小
   * @returns R<PageInfo<List<Role>>>
   */
  queryPageList: (params: any, pageNum: number, pageSize: number) => {
    return post(`/roles/list?pageNum=${pageNum}&pageSize=${pageSize}`, params)
  },

  /**
   * 获取所有角色（不分页，用于下拉选择）
   * @returns R<List<Role>>
   */
  queryAllList: () => {
    return get('roles/all', {})
  },

  /**
   * 新增角色
   * @param params 角色信息
   * @returns R<>
   */
  add: (params: any) => {
    return post('roles/add', params)
  },

  /**
   * 修改角色
   * @param params 角色信息
   * @returns R<>
   */
  update: (params: any) => {
    return post('roles/update', params)
  },

  /**
   * 删除角色
   * @param id 角色 ID
   * @returns R<>
   */
  delete: (id: number) => {
    return del(`roles/delete/${id}`, {})
  },

  /**
   * 批量删除角色
   * @param ids 角色 ID 数组
   * @returns R<>
   */
  batchDelete: (ids: number[]) => {
    return del('roles/batchDelete', ids)
  },

  /**
   * 获取角色的权限 ID 列表
   * @param roleId 角色 ID
   * @returns R<List<number>>
   */
  getRolePermissions: (roleId: number) => {
    return get(`roles/permissions/${roleId}`, {})
  },

  /**
   * 为角色分配权限
   * @param roleId 角色 ID
   * @param permissionIds 权限 ID 数组
   * @returns R<>
   */
  assignPermissions: (roleId: number, permissionIds: number[]) => {
    return post('roles/assignPermissions', {
      roleId,
      permissionIds
    })
  }
}
