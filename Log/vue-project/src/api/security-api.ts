import {get,post,del} from '@/utils/request'

export const securityApi = {
    /**
     * 修改密码
     * @param param
     * @returns
     * * */
    changePassword: (param :any)=>{
        return post('/admin/security-log/changePassword',param)
    },

    /**
     * 获取安全设置信息
     * @returns
     * * */
    getSecurityInfo: ()=>{
        return get('/admin/security-log/securityInfo', {

        })
    },



    /**
     * 获取登录记录
     * @param pageNum
     * @param pageSize
     * @returns
     * * */
    getLoginLogs:(pageNum:number,pageSize:number)=>{
        return get('/admin/security-log/loginLogs', {
            pageNum,
            pageSize
        })
    },

    /**
     * 获取登录设备列表
     * @param pageNum
     * @param pageSize
     * @returns
     * * */
    getLoginDevices:(pageNum:number,pageSize:number)=>{
        return get('/admin/security-log/loginDevices', {
            pageNum,
            pageSize
        })
    },

    /**
     * 获取所有用户的登录设备列表（仅限管理员）
     * @param pageNum
     * @param pageSize
     * @returns
     * * */
    getAllLoginDevices:(pageNum:number,pageSize:number)=>{
        return get('/admin/security-log/allLoginDevices', {
            pageNum,
            pageSize
        })
    },

    /**
     * 强制下线设备
     * @param params 包含设备信息的对象
     * @returns
     * * */
    forceLogout:(params: {deviceInfo?: string, ipAddress?: string, token?: string})=>{
        return post('/admin/security-log/forceLogout', params)
    }
}
