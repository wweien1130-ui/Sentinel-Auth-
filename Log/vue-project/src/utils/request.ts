import axios, { type AxiosRequestConfig } from 'axios';
import { saveLocalStorage, getLocalStorage, clearLocalStorage, getSessionStorage } from '@/utils/utils';
import Constants from '@/utils/constants';
import { ElMessage, ElMessageBox } from 'element-plus';

// token的名称 需要和服务端 配置的对应
const TOKEN_NAME = 'satoken';

// 环境变量类型声明
interface ImportMeta {
  env: {
    BASE_URL: string
  }
}

// 创建axios对象
const request = axios.create({
  // baseURL: import.meta.env.VITE_APP_API_URL,
  baseURL: (import.meta as any).env.VITE_APP_API_URL,
});

// 退出系统
function logout() {
  // clearLocalStorage();// 这会清除所有存储的token！
  // 只清除token，而不是清除所有localStorage
  localStorage.removeItem(Constants.TOKEN_STORAGE_KEY);
  sessionStorage.removeItem(Constants.TOKEN_STORAGE_KEY);
  location.href = '/login';
}

// ========================================== 请求拦截器 ==========================================

/*

request.interceptors.request.use(
  (config) => {
    // 在发送请求之前消息头加入token token
    let token = getLocalStorage(Constants.TOKEN_STORAGE_KEY);
    if (!token) {
      // 如果localStorage中没有，检查sessionStorage
      token = getSessionStorage(Constants.TOKEN_STORAGE_KEY);
    }
    if (token) {
      config.headers[TOKEN_NAME] = token;
    } else {
      delete config.headers[TOKEN_NAME];
    }
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);
*/

//使用Pinia获取token
import { useUserStore } from '@/stores/userStore'

request.interceptors.request.use((config) => {
  const userStore = useUserStore()
  const token = userStore.getToken()

  if (token) {
    config.headers[TOKEN_NAME] = token
  }
  return config
})
// ========================================== 响应拦截器 ==========================================
// 添加响应拦截器
request.interceptors.response.use(
  (response) => {
    // 根据content-type，判断是否为json数据
    let contentType = response.headers['content-type'] ? response.headers['content-type'] : response.headers['Content-Type'];
    if (contentType.indexOf('application/json') === -1) {
      return Promise.resolve(response);
    }

    // 如果返回的数据类型是Blob
    if (response.data && response.data instanceof Blob) {
      return Promise.reject(response.data);
    }

    const res = response.data;
    if (res.code && res.code !== 200) {
      // token过期或者账号已在别处登录 (401状态码)
      if (res.code === 401 || res.code === 11012 || res.code === 11011) {
        ElMessage.closeAll();
        ElMessage.error('您没有登录，请重新登录');
        setTimeout(logout, 300);
        // 创建标准错误对象，保持与axios错误格式一致
        const error: any = new Error(res.message || '请求失败');
        error.response = response;
        error.data = res;
        return Promise.reject(error);
      }

      // 权限不足 (403状态码)
      if (res.code === 403) {
        ElMessage.closeAll();
        ElMessage.error(res.message || '您没有权限访问此功能');
        // 创建标准错误对象，保持与axios错误格式一致
        const error: any = new Error(res.message || '无权限访问');
        error.response = response;
        error.data = res;
        error.isPermissionError = true; // 标记为权限错误
        return Promise.reject(error);
      }

      // 长时间未操作系统，需要重新登录
      if (res.code === 30001) {
        ElMessageBox.confirm('您需要重新登陆', '确认退出登录', {
          confirmButtonText: '重新登陆',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
          logout();
        }).catch(() => {
          setTimeout(logout, 3000);
        });
        // 创建标准错误对象
        const error: any = new Error(res.message || '需要重新登录');
        error.response = response;
        error.data = res;
        return Promise.reject(error);
      }

      ElMessage.closeAll();
      if (res.message) {
        ElMessage.error(res.message);
      }
      // 创建标准错误对象，保持与axios错误格式一致
      const error: any = new Error(res.message || '请求失败');
      error.response = response;
      error.data = res;
      return Promise.reject(error);
    } else {
      return Promise.resolve(res);
    }
  },
  (error) => {
    // 对响应错误做点什么
    if (error.message.indexOf('timeout') !== -1) {
      ElMessage.closeAll();
      ElMessage.error('网络超时');
    } else if (error.message === 'Network Error') {
      ElMessage.closeAll();
      ElMessage.error('网络连接错误');
    } else if (error.message.indexOf('Request') !== -1) {
      ElMessage.closeAll();
      ElMessage.error('网络发生错误');
    }
    return Promise.reject(error);
  }
);

// ========================================== 通用请求, get, post ==========================================
/**
 * 通用请求封装
 * @param config
 */
export const http = (config: AxiosRequestConfig<any>) => {
  return request.request(config);
};

/**
 * get请求
 */
export const get = (url: string, params: any) => {
  return http({ url, method: 'get', params });
};

/**
 * post请求
 */
// export const post = (url: string, data: {}, p0: { headers: { 'Content-Type': string; }; }) => {
export const post = (url: string, data: {}, config?: AxiosRequestConfig) => {
  return http({
    data,
    url,
    method: 'post',
    ...config

  });
};

/**
 * delete请求
 */
export const del = (url: string, data: {} = {}) => {
  return http({
    data,
    url,
    method: 'delete'
  });
};

export default request;
