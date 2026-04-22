import request from '@/utils/request';

export const generateAgreement = (orderId) => request.get(`/agreement/generate/${orderId}`);

export const signAgreement = (orderId, signature) =>
    request.post(`/agreement/sign/${orderId}`, null, {params: {signature}});

export const getAgreementStatus = (orderId) => request.get(`/agreement/status/${orderId}`);

export const purchaseInsurance = (orderId) => request.post(`/agreement/insurance/${orderId}`);
