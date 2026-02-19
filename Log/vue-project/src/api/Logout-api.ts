import {post} from '@/utils/request'


export const logoutApu = {

  logout:(param:any)=>{
    return post('/logout',param);
  }
}
