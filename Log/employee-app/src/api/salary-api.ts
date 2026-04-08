import request from './request'


/**
 * 获取我的工资条
 * @param month 月份
 * @returns 工资条
 */
export const getSalaryByMonth = (month: Date | string) => {
  let monthStr: string
  if (month instanceof Date) {
    const year = month.getFullYear()
    const m = month.getMonth() + 1
    monthStr = `${year}-${m.toString().padStart(2, '0')}-01`
  } else {
    monthStr = month
  }
  return request({
    url: '/employee/salary/by-month',
    method: 'get',
    params: {
      month: monthStr
    }
  })
}

/**
 * 生成工资条
 * @param month 月份
 * @returns 工资条
 */
export const generateSalary = (month: Date | string) => {
  let monthStr: string
  if (month instanceof Date) {
    const year = month.getFullYear()
    const m = month.getMonth() + 1
    monthStr = `${year}-${m.toString().padStart(2, '0')}-01`
  } else {
    monthStr = month
  }
  return request({
    url: '/employee/salary/generate',
    method: 'post',
    params: {
      month: monthStr
    }
  })
}

/**
 * 获取我的工资历史
 * @param startDate 开始日期
 * @param endDate 结束日期
 * @returns 工资历史
 */
export const getSalaryList = (startMonth: string, endMonth: string) => {
  return request({
    url: '/employee/salary/list',
    method: 'get',
    params: {
      startMonth,
      endMonth
    }
  })
}