import request from '@/utils/request';

export const loginAdmin = (data) => request.post('/auth/login', data);

export const getAdminDashboard = () => request.get('/admin/dashboard');
export const getGlobalStats = () => request.get('/admin/dashboard/stats');
export const getOrderTrend = (days = 7) => request.get('/admin/dashboard/order-trend', {params: {days}});
export const getMerchantRanking = (limit = 10) => request.get('/admin/dashboard/merchant-ranking', {params: {limit}});
export const getAbnormalAlerts = () => request.get('/admin/dashboard/abnormal-alerts');
export const getPetHealthDistribution = () => request.get('/admin/dashboard/pet-health-distribution');

export const listUsers = (params) => request.get('/admin/users', {params});
export const toggleUserStatus = (userId, status) => request.put(`/admin/user/status/${userId}`, null, {params: {status}});

export const listPendingMerchants = (params) => request.get('/admin/merchants/pending', {params});
export const auditMerchant = (merchantId, auditStatus, auditRemark = '') =>
    request.put(`/admin/merchant/audit/${merchantId}`, null, {params: {auditStatus, auditRemark}});

export const listAdminWorkOrders = (params) => request.get('/workorder/admin/all', {params});
export const handleWorkOrder = (workOrderId, status, handleResult) =>
    request.put('/workorder/admin/handle', null, {params: {workOrderId, status, handleResult}});

export const listPricingRules = () => request.get('/pricing/all');
export const createPricingRule = (data) => request.post('/pricing/rule', data);
export const updatePricingRule = (data) => request.put('/pricing/rule', data);
export const deletePricingRule = (ruleId) => request.delete(`/pricing/rule/${ruleId}`);
