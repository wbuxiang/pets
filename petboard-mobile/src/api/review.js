import request from '@/utils/request';

export const createReview = (data) => request.post('/review', data);

export const getOrderReview = (orderId) => request.get(`/review/order/${orderId}`);
