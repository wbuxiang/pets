import request from '@/utils/request';

// 登录
export const login = (data) => request.post('/auth/login', data);

// 注册
export const register = (data) => request.post('/auth/register', data);

// 获取用户信息
export const getUserInfo = (id) => request.get(`/user/${id}`);
