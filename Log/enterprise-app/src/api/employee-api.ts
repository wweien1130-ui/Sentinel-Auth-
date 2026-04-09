import request from './request'

export const getEmployeeList = (params: any, pageNum: number, pageSize: number) => {
  return request({
    url: '/users/list',
    method: 'post',
    data: params,
    params: { pageNum, pageSize }
  })
}

export const addEmployee = (data: any) => {
  return request({
    url: '/users/add',
    method: 'post',
    data
  })
}

export const updateEmployee = (data: any) => {
  return request({
    url: '/users/update',
    method: 'post',
    data
  })
}

export const deleteEmployee = (id: number) => {
  return request({
    url: `/users/delete/${id}`,
    method: 'delete'
  })
}

export const getEmployeeById = (id: number) => {
  return request({
    url: `/users/${id}`,
    method: 'get'
  })
}

export const getAllPositions = () => {
  return request({
    url: '/position/all',
    method: 'get'
  })
}