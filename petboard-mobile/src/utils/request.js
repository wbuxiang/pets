import axios from 'axios';
import {showToast} from 'vant';

const request = axios.create({
    baseURL: 'http://localhost:8080/api',
    timeout: 10000,
});

// 请求拦截器：添加 JWT Token
request.interceptors.request.use(
    (config) => {
        const token = localStorage.getItem('token');
        if (token) {
            config.headers.Authorization = `Bearer ${token}`;
        }
        return config;
    },
    (error) => Promise.reject(error)
);

// 响应拦截器：统一错误处理
request.interceptors.response.use(
    (response) => {
        const res = response.data;
        if (res.code !== 200) {
            showToast(res.message || '请求失败');
            return Promise.reject(new Error(res.message));
        }
        return res;
    },
    (error) => {
        if (error.response?.status === 401) {
            showToast('未登录或登录已过期');
            localStorage.removeItem('token');
            localStorage.removeItem('user');
            window.location.href = '/login';
        } else {
            showToast(error.message || '网络异常');
        }
        return Promise.reject(error);
    }
);

export default request;
