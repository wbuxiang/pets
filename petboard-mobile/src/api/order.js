import request from '@/utils/request';

// 创建订单
export const createOrder = (data) => request.post('/order', data);

// 接单
export const acceptOrder = (id) => request.put(`/order/accept/${id}`);

// 拒单
export const rejectOrder = (id, data) => request.put(`/order/reject/${id}`, data);

// 取消订单
export const cancelOrder = (id) => request.put(`/order/cancel/${id}`);

// 完成订单
export const completeOrder = (id) => request.put(`/order/complete/${id}`);

// 我的订单
export const listMyOrders = (params) => request.get('/order/my', {params});

// 商家订单
export const listMerchantOrders = (params) => request.get('/order/merchant', {params});
