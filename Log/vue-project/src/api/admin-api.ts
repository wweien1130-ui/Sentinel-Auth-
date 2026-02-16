import {get,post,del} from '@/utils/request'

export const adminApi = {
    /**
     * 添加管理员
     * @param param
     * @returns
     * **/ 
    add: (param:any)=>{
        return post('admin/add',param)
    }, 

    /**
     * 修改管理员
     * @param param
     * @returns
     * **/ 
    update:(param:any)=>{
        return post('admin/update',param)
    },

    /**
     * 删除管理员
     * @param param
     * @returns
     * **/ 
    delete:(id:any)=>{
        return del('admin/delete/' + id,{})
    },

    /**
     * 获取管理员列表
     * @param param
     * @returns
     * **/ 
    queryPageList:(param:any,pageNum:any,pageSize:any)=>{
        
        return post('admin/list?pageNum='+pageNum+'&pageSize='+pageSize,param)
    },
    
}