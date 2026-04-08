import request from './request'

/**
 * 获取用户信息
 */
export const getUserProfile = () => {
    return request.get('/employee/profile')
}
/**
 * 修改密码
 */
export const changePasswordAPI = (data: any) => {
    return request.post('/employee/change-password', data)
}


/**
 * 更新联系方式
 */
export const updateContactInfo = (data: any) => {
    return request.post('/employee/update-contact', data)
}
