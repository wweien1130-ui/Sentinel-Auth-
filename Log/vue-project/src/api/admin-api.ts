import {get,post,del} from '@/utils/request'

export const adminApi = {
    /**
     * 添加管理员
     * @param param
     * @returns
     * **/
    // add: (param:any)=>{
    //     return post('admin/add',param)
    // },

    add: (param: any, file?: File) => {
      const formData = new FormData()
      // 直接将参数作为JSON字符串添加到formData中
      formData.append('admin', JSON.stringify(param))
      if (file) {
        formData.append('file', file)
      }

      // 使用 FormData 时，不要手动设置 Content-Type，让浏览器自动添加 boundary
      return post('admin/addWithAvatar', formData)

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
     * 修改管理员并上传头像
     * @param param
     * @param file
     * @returns
     * **/
    updateWithAvatar: (param: any, file?: File) => {
      const formData = new FormData()
      formData.append('admin', JSON.stringify(param))
      if (file) {
        formData.append('file', file)
      }
      return post('admin/updateWithAvatar', formData)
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

  /**
   * 批量删除管理员
   * @param ids
   * @returns
   * **/
  batchDelete:(ids:number[])=>{
    return del('admin/batchDelete', ids)
  }


}
