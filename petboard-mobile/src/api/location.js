import request from '@/utils/request';

export const searchNearbyMerchants = (params) =>
    request.get('/location/nearby-merchants', {params});
