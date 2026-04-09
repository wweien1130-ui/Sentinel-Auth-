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
