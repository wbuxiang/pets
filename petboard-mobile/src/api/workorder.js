import request from '@/utils/request';

export const createWorkOrder = (data) => request.post('/workorder', data);

export const listMyWorkOrders = (params) => request.get('/workorder/my', {params});
