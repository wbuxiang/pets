import request from '@/utils/request';

export const recommendCages = (params) => request.get('/schedule/recommend', {params});

export const checkCageAvailability = (cageId, params) =>
    request.get(`/schedule/cage/${cageId}/availability`, {params});
