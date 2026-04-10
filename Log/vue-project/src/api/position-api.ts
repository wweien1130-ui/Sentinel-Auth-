import { get, post, del } from '@/utils/request'

export const positionApi = {
  /**
   * 分页查询职位列表
   * @param params 查询条件
   * @param pageNum 页码（前端固定传递）
   * @param pageSize 每页大小（前端固定传递）
   * @returns R<PageInfo<List<Position>>>
   */
  queryPageList: (params: any, pageNum: number, pageSize: number) => {
    return post(`/org/position/list?pageNum=${pageNum}&pageSize=${pageSize}`, params)
  },

  /**
   * 获取所有职位列表（下拉框用）
   * @returns R<List<Position>>
   */
  getAllPositions: () => {
    return get('/org/position/all', {})
  },

  /**
   * 新增职位
   * @param params 职位信息
   * @returns R<>
   */
  add: (params: any) => {
    return post('/org/position/add', params)
  },

  /**
   * 修改职位
   * @param params 职位信息
   * @returns R<>
   */
  update: (params: any) => {
    return post('/org/position/update', params)
  },

  /**
   * 删除职位
   * @param id 职位 ID
   * @returns R<>
   */
  delete: (id: number) => {
    return del(`org/position/delete/${id}`, {})
  },

  /**
   * 批量删除职位
   * @param ids 职位 ID 数组
   * @returns R<>
   */
  batchDelete: (ids: number[]) => {
    return del('org/position/batchDelete', ids)
  },

  /**
   * 获取职位详情
   * @param id 职位 ID
   * @returns R<Position>
   */
  getById: (id: number) => {
    return get(`/org/position/${id}`, {})
  }
}
