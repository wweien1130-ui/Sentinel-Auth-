import { get, post, del } from '@/utils/request'

export const organizationApi = {
  /**
   * 获取组织树形结构
   * @returns R<List<Organization>>
   */
  getTree: () => {
    return get('/org/organization/tree', {})
  },

  /**
   * 分页查询组织列表
   * @param params 查询条件
   * @param pageNum 页码（前端固定传递）
   * @param pageSize 每页大小（前端固定传递）
   * @returns R<PageInfo<List<Organization>>>
   */
  queryPageList: (params: any, pageNum: number, pageSize: number) => {
    return post(`/org/organization/list?pageNum=${pageNum}&pageSize=${pageSize}`, params)
  },


  /**
   * 查询所有组织列表
   * @returns R<List<Organization>>
   */
  queryAllList:()=>{
    return get('/org/organization/list', {})
  },

  /**
   * 新增组织
   * @param params 组织信息
   * @returns R<>
   */
  add: (params: any) => {
    return post('/org/organization/add', params)
  },

  /**
   * 修改组织
   * @param params 组织信息
   * @returns R<>
   */
  update: (params: any) => {
    return post('/org/organization/update', params)
  },

  /**
   * 删除组织
   * @param id 组织 ID
   * @returns R<>
   */
  delete: (id: number) => {
    return del(`org/organization/delete/${id}`, {})
  },

  /**
   * 获取组织详情
   * @param id 组织 ID
   * @returns R<Organization>
   */
  getById: (id: number) => {
    return get(`/org/organization/${id}`, {})
  },

  /**
   * 展开/折叠组织树
   * @param expand 是否展开
   */
  expandTree: (expand: boolean) => {
    return post('/org/organization/expand', { expand })
  }
}
