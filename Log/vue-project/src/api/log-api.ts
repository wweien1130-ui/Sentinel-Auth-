import {get,post,del} from '@/utils/request'

export const logApi = {
    /**
     * 分页查询操作日志列表
     * @param queryForm 查询条件
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @returns
     * **/

    queryPageList: (queryForm: any,pageNum:number,pageSize:number)=> {
        return get('admin/log/queryPageList',{
            ... queryForm,
            pageNum:pageNum,
            pageSize:pageSize
        })
    },

    /***
    根据id删除操作日志
    @param id 日志id
    @returns
    */

    delete:(id:number)=>{
        return del(`admin/log/delete/${id}`)
    },

    /**
     * 批量删除操作日志
     * @param ids 日志id数组
     * @returns
     * **/

    batchDelete:(ids:number[])=>{
        return del('admin/log/batchDelete',{ids})
    },

    /**
     * 清空操作日志
     * @returns
     * * */

    clearAll:()=>{
        return del('admin/log/clearAll')
    },

    /**
     * 导出操作日志
     * @param queryForm 查询条件
     * @returns
     * * */

    exportLogs:(queryForm:any)=>{
        return post('admin/log/export',queryForm,{
            responseType:'blob'
        })
    },

    /**
     * 获取最近操作日志
     * @returns
     * */
    getRecentLogs:()=>{
        return get('admin/log/recent',{})
    },

    /**
     * 获取日志详情
     * @param id 日志id
     * @returns
     */
    getLogDetail:(id:number)=>{
        return get(`admin/log/detail/${id}`,{})
    }
}
