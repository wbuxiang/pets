import request from '@/utils/request';

// 添加宠物
export const addPet = (data) => request.post('/pet', data);

// 修改宠物
export const updatePet = (data) => request.put('/pet', data);

// 删除宠物
export const deletePet = (id) => request.delete(`/pet/${id}`);

// 我的宠物列表
export const listMyPets = (params) => request.get('/pet/my', {params});

// 宠物详情
export const getPetDetail = (id) => request.get(`/pet/${id}`);
