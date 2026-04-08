import request from './request'

export const getUserProfile = () => {
  return request.get('/employee/profile')
}

export const getAttendanceStats = (year?: number, month?: number) => {
  return request.get('/employee/attendance-stats', {
    params: { year, month }
  })
}

export const getTodayAttendance = () => {
  return request.get('/employee/attendance/today')
}

export const getApprovalLeaveCount = () => {
  return request.get('/employee/leave/approval-list')
}

export const getSalaryByMonth = (year: number, month: number) => {
  const salaryMonth = `${year}-${String(month).padStart(2, '0')}-01`
  return request.get('/salary-slip/get-by-month', {
    params: { salaryMonth }
  })
}