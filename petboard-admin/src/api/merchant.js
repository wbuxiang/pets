import request from '@/utils/request';

export const getMerchantProfile = () => request.get('/merchant/audit/status');
export const submitMerchantProfile = (data) => request.post('/merchant/audit/submit', data);
export const updateMerchantLocation = (merchantId, latitude, longitude) =>
    request.put(`/location/merchant/${merchantId}/location`, null, {params: {latitude, longitude}});

export const listMerchantCages = (params) => request.get('/merchant/cage/list', {params});
export const createMerchantCage = (data) => request.post('/merchant/cage', data);
export const updateMerchantCage = (data) => request.put('/merchant/cage', data);
export const deleteMerchantCage = (id) => request.delete(`/merchant/cage/${id}`);

export const listMyServices = () => request.get('/service/my');
export const createServiceItem = (data) => request.post('/service/add', data);
export const updateServiceItem = (data) => request.put('/service/update', data);
export const toggleServiceItem = (id, status) => request.put(`/service/toggle/${id}`, null, {params: {status}});
export const deleteServiceItem = (id) => request.delete(`/service/delete/${id}`);

export const listMerchantOrders = (params) => request.get('/merchant/order/list', {params});
export const acceptMerchantOrder = (id) => request.put(`/merchant/order/${id}/accept`);
export const rejectMerchantOrder = (id) => request.put(`/merchant/order/${id}/reject`);
export const startMerchantOrder = (id) => request.put(`/merchant/order/${id}/start`);
