import request from '@/utils/request';

export const getMerchantServices = (merchantId) => request.get(`/service/merchant/${merchantId}`);
