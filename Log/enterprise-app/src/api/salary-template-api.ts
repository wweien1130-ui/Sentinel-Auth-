import request from './request'

export const getSalaryTemplateList = (orgId: number) => {
  return request({
    url: '/enterprise/salary-template/list',
    method: 'get',
    params: { orgId }
  })
}

export const getSalaryTemplate = (orgId: number, positionLevel: string) => {
  return request({
    url: '/enterprise/salary-template/get',
    method: 'get',
    params: { orgId, positionLevel }
  })
}

export const saveSalaryTemplate = (data: any) => {
  return request({
    url: '/enterprise/salary-template/save',
    method: 'post',
    data
  })
}

export const activateSalaryTemplate = (templateId: number) => {
  return request({
    url: '/enterprise/salary-template/activate',
    method: 'post',
    params: { templateId }
  })
}

export const deleteSalaryTemplate = (templateId: number) => {
  return request({
    url: `/enterprise/salary-template/${templateId}`,
    method: 'delete'
  })
}