import request from './request'

export const getCompanySettings = (orgId: number, settingKey: string) => {
  return request({
    url: '/enterprise/settings/get',
    method: 'get',
    params: { orgId, settingKey }
  })
}

export const setCompanySettings = (orgId: number, settingKey: string, settingValue: string, description?: string) => {
  return request({
    url: '/enterprise/settings/set',
    method: 'post',
    params: { orgId, settingKey, settingValue, description }
  })
}

export const getAllCompanySettings = (orgId: number) => {
  return request({
    url: '/enterprise/settings/all',
    method: 'get',
    params: { orgId }
  })
}