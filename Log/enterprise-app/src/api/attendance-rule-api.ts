import request from './request'

export const getAttendanceRuleList = (orgId: number) => {
  return request({
    url: '/enterprise/attendance-rule/list',
    method: 'get',
    params: { orgId }
  })
}

export const getActiveAttendanceRule = (orgId: number) => {
  return request({
    url: '/enterprise/attendance-rule/active',
    method: 'get',
    params: { orgId }
  })
}

export const saveAttendanceRule = (data: any) => {
  return request({
    url: '/enterprise/attendance-rule/save',
    method: 'post',
    data
  })
}

export const activateAttendanceRule = (ruleId: number) => {
  return request({
    url: '/enterprise/attendance-rule/activate',
    method: 'post',
    params: { ruleId }
  })
}

export const deleteAttendanceRule = (ruleId: number) => {
  return request({
    url: `/enterprise/attendance-rule/${ruleId}`,
    method: 'delete'
  })
}