import request from '@/utils/request';

export const createOrder = (data) => request.post('/order', data);

export const getOrderDetail = (orderId) => request.get(`/order/${orderId}`);

export const listMyOrders = (params) => request.get('/order/my', {params});

export const cancelOrder = (orderId) => request.put(`/order/${orderId}/cancel`);

export const completeOrder = (orderId) => request.put(`/order/${orderId}/complete`);

export const getTimelineLogs = (orderId) => request.get(`/order/timeline/${orderId}`);
