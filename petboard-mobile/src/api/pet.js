import request from '@/utils/request';

export const addPet = (data) => request.post('/pet', data);

export const updatePet = (data) => request.put('/pet', data);

export const deletePet = (id) => request.delete(`/pet/${id}`);

export const listMyPets = (params) => request.get('/pet/my', {params});

export const getPetDetail = (id) => request.get(`/pet/${id}`);
