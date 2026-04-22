import request from '@/utils/request';

export const createPayment = (orderId) => request.post(`/payment/create/${orderId}`);

export const getPaymentStatus = (paymentNo) => request.get(`/payment/status/${paymentNo}`);

export const applyRefund = (orderId, reason) =>
    request.post(`/payment/refund/${orderId}`, null, {params: {reason}});
