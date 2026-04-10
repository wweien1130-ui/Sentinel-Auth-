import { get, post, del } from '@/utils/request'

export const departmentApi = {
  /**
   * 分页查询部门列表
   * @param params 查询条件
   * @param pageNum 页码（前端固定传递）
   * @param pageSize 每页大小（前端固定传递）
   * @returns R<PageInfo<List<Department>>>
   */
  queryPageList: (params: any, pageNum: number, pageSize: number) => {
    return post(`/org/department/list?pageNum=${pageNum}&pageSize=${pageSize}`, params)
  },

  /**
   * 获取所有部门列表（下拉框用）
   * @returns R<List<Department>>
   */
  getAllDepartments: () => {
    return get('/org/department/all', {})
  },

  /**
   * 新增部门
   * @param params 部门信息
   * @returns R<>
   */
  add: (params: any) => {
    return post('/org/department/add', params)
  },

  /**
   * 修改部门
   * @param params 部门信息
   * @returns R<>
   */
  update: (params: any) => {
    return post('/org/department/update', params)
  },

  /**
   * 删除部门
   * @param id 部门 ID
   * @returns R<>
   */
  delete: (id: number) => {
    return del(`org/department/delete/${id}`, {})
  },

  /**
   * 批量删除部门
   * @param ids 部门 ID 数组
   * @returns R<>
   */
  batchDelete: (ids: number[]) => {
    return del(`org/department/batchDelete`, { data: ids })
  },

  /**
   * 获取部门详情
   * @param id 部门 ID
   * @returns R<Department>
   */
  getById: (id: number) => {
    return get(`/org/department/${id}`, {})
  },

  /**
   * 获取部门人员分布
   * @returns R<List<any>>
   */
  getDistribution: () => {
    return get('/org/department/distribution', {})
  }
}
