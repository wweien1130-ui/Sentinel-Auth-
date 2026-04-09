import request from './request'

export const getDepartmentList = (params: any, pageNum: number, pageSize: number) => {
  return request({
    url: '/department/list',
    method: 'post',
    data: params,
    params: { pageNum, pageSize }
  })
}

export const getAllDepartments = () => {
  return request({
    url: '/department/all',
    method: 'get'
  })
}

export const addDepartment = (data: any) => {
  return request({
    url: '/department/add',
    method: 'post',
    data
  })
}

export const updateDepartment = (data: any) => {
  return request({
    url: '/department/update',
    method: 'post',
    data
  })
}

export const deleteDepartment = (id: number) => {
  return request({
    url: `/department/delete/${id}`,
    method: 'delete'
  })
}

export const getDepartmentById = (id: number) => {
  return request({
    url: `/department/${id}`,
    method: 'get'
  })
}