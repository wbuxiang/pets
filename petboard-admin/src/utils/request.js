import axios from 'axios';
import {ElMessage} from 'element-plus';

const apiBaseURL = import.meta.env.VITE_API_BASE_URL || '/api';

const request = axios.create({
    baseURL: apiBaseURL,
    timeout: 10000
});

request.interceptors.request.use(
    (config) => {
        const token = localStorage.getItem('adminToken');
        if (token) {
            config.headers.Authorization = `Bearer ${token}`;
        }
        return config;
    },
    (error) => Promise.reject(error)
);

request.interceptors.response.use(
    (response) => {
        const res = response.data;
        if (Number(res.code) !== 200) {
            ElMessage.error(res.message || '请求失败');
            return Promise.reject(new Error(res.message || '请求失败'));
        }
        return res;
    },
    (error) => {
        if (error.response?.status === 401) {
            ElMessage.error('登录已失效，请重新登录');
            localStorage.removeItem('adminToken');
            localStorage.removeItem('adminUser');
            window.location.href = '/login';
        } else {
            ElMessage.error(error.response?.data?.message || error.message || '网络异常');
        }
        return Promise.reject(error);
    }
);

export default request;
