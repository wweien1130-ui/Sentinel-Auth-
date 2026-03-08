import {get,post} from '@/utils/request'

export const systemApi = {
    /**
     * 获取基础设置
     * @returns
     * * */
    getBasicSettings: () => {
        return get('/admin/system/basicSettings', {})
    },

    /**
     * 保存基础设置
     * @param params
     * @returns
     * * */
    saveBasicSettings: (params: any) => {
        return post('/admin/system/saveBasicSettings', params)
    },

    /**
     * 获取备份设置
     * @returns
     * * */
    getBackupSettings: () => {
        return get('/admin/system/backupSettings', {})
    },

    /**
     * 保存备份设置
     * @param params
     * @returns
     * * */
    saveBackupSettings: (params: any) => {
        return post('/admin/system/saveBackupSettings', params)
    },

    /**
     * 创建备份
     * @param backupSetting
     * @returns
     * * */
    createBackup: (backupSetting: any) => {
        return post('/admin/system/createBackup', backupSetting)
    },

    /**
     * 恢复备份
     * @param fileName
     * @returns
     * * */
    restoreBackup: (fileName: string) => {
        return post('/admin/system/restoreBackup', { fileName })
    },

    /**
     * 删除备份
     * @param fileName
     * @returns
     * * */
    deleteBackup: (fileName: string) => {
        return post('/admin/system/deleteBackup', { fileName })
    },

    /**
     * 清理备份
     * @returns
     * * */
    cleanBackups: () => {
        return post('/admin/system/cleanBackups', {})
    },

    /**
     * 获取备份列表
     * @returns
     * * */
    getBackupList: () => {
        return get('/admin/system/backupList', {})
    },

    /**
     * 获取日志列表
     * @param pageNum
     * @param pageSize
     * @returns
     * * */
    getLogs: (pageNum: number, pageSize: number) => {
        return get('/admin/system/logs', {
            pageNum,
            pageSize
        })
    },

    /**
     * 获取系统日志列表
     * @param pageNum
     * @param pageSize
     * @returns
     * * */
    getSystemLogs: (pageNum: number, pageSize: number) => {
        return get('/admin/system/systemLogs', {
            pageNum,
            pageSize
        })
    },

    /**
     * 搜索日志
     * @param params
     * @param pageNum
     * @param pageSize
     * @returns
     * * */
    searchLogs: (params: any, pageNum: number, pageSize: number) => {
        return post('/admin/system/searchLogs', {
            ...params,
            pageNum,
            pageSize
        })
    },

    /**
     * 搜索系统日志
     * @param params
     * @param pageNum
     * @param pageSize
     * @returns
     * * */
    searchSystemLogs: (params: any, pageNum: number, pageSize: number) => {
        return post('/admin/system/searchSystemLogs', {
            ...params,
            pageNum,
            pageSize
        })
    },

    /**
     * 导出日志
     * @param params
     * @returns
     * * */
    exportLogs: (params: any) => {
        return post('/admin/system/exportLogs', params, {
            responseType: 'blob'
        })
    },

    /**
     * 导出系统日志
     * @param params
     * @returns
     * * */
    exportSystemLogs: (params: any) => {
        return post('/admin/system/exportSystemLogs', params, {
            responseType: 'blob'
        })
    },

    /**
     * 清理日志
     * @returns
     * * */
    cleanLogs: () => {
        return post('/admin/system/cleanLogs', {})
    },

    /**
     * 清理系统日志
     * @param days 保留天数
     * @returns
     * * */
    cleanSystemLogs: (days: number) => {
        return post('/admin/system/cleanSystemLogs', {}, {
            params: { days }
        })
    }
}
