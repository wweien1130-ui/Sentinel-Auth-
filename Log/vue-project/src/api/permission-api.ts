import { get, post, del } from '@/utils/request'

export const permissionApi = {
  /**
   * 获取权限列表（VO树形结构）
   * @returns R<List<PermissionVO>>
   */
  queryTreeList: () => {
    return get('permissions/tree', {})
  },

  /**
   * 获取权限列表（平铺结构）
   * @returns R<List<Permission>>
   */
  queryAllList: () => {
    return get('permissions/all', {})
  },

  /**
   * 新增权限
   * @param params 权限信息
   * @returns R<>
   */
  add: (params: any) => {
    return post('permissions/add', params)
  },

  /**
   * 修改权限
   * @param params 权限信息
   * @returns R<>
   */
  update: (params: any) => {
    return post('permissions/update', params)
  },

  /**
   * 删除权限
   * @param id 权限 ID
   * @returns R<>
   */
  delete: (id: number) => {
    return del(`permissions/delete/${id}`, {})
  },

  /**
   * 批量删除权限
   * @param ids 权限 ID 数组
   * @returns R<>
   */
  batchDelete: (ids: number[]) => {
    return del('permissions/batchDelete', ids)
  }
}
