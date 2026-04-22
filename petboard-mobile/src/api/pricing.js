import request from '@/utils/request';

export const calculatePrice = (params) => request.post('/pricing/calculate', null, {params});

export const getActivePricingRules = () => request.get('/pricing/active');
