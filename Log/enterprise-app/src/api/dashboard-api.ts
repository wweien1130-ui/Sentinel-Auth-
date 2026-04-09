import request from './request'

export const getEmployeeCount = () => {
  return request({
    url: '/enterprise/employee/count',
    method: 'get'
  })
}

export const getDepartmentCount = () => {
    return request({
        url: '/enterprise/department/count',
        method: 'get'
    })
}

export  const getTodayAttendance = () => {
    return request({
        url: '/enterprise/attendance/today',
        method: 'get'
    })
}

export const getLeaveCount = () => {

    return request({
        url: '/enterprise/leave/count',
        method: 'get'
    })
}

export const getDepartmentDistribution = () => {
  return request({
    url: '/department/distribution',
    method: 'get'
  })
}

export const getRecentOperationLogs = (limit: number = 10) => {
  return request({
    url: '/log/recent',
    method: 'get',
    params: { limit }
  })
}

export const getAttendanceStats = (year?: number, month?: number) => {
  return request({
    url: '/enterprise/attendance/stats',
    method: 'get',
    params: { year, month }
  })
}