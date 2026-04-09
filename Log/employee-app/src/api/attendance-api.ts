import request from './request'

/**
 * 获取考勤规则和打卡状态
 * **/
export const getAttendanceRuleStatus = () => {
    return request.get('/employee/attendance/rule-status')
}

/**
 *  "员工上下班打卡"
 * **/
export const checkInOut = (checkType:string) =>{
    return request.post('/employee/attendance/check-in-out',null,{
        params:{checkType}
    })
}
/**
 *  "获取员工月考勤记录"
 * **/
export const getMonthlyAttendance = (year:number,month:number)=>{
    return request.get('/employee/attendance/monthly',{
        params:{year,month}
    })
}
/**
 *  "获取员工今日考勤记录"
 * **/
export const getTodayAttendance = ()=>{
    return request.get('/employee/attendance/today')
}
/**
 *  "获取员工指定日期考勤记录"
 * **/
export const getAttendanceByDate = (date:string)=>{
    return request.get('/employee/attendance/by-date',{
        params:{date}
    })
}