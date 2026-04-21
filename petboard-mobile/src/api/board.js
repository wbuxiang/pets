import request from '@/utils/request';

// 发布找寄养
export const publishNeedBoarding = (data) => request.post('/board/need', data);

// 发布提供寄养
export const publishOfferBoarding = (data) => request.post('/board/offer', data);

// 修改帖子
export const updateBoard = (data) => request.put('/board', data);

// 删除帖子
export const deleteBoard = (id) => request.delete(`/board/${id}`);

// 公开查询帖子
export const listPublicBoards = (params) => request.get('/board/public', {params});

// 我的帖子
export const listMyBoards = (params) => request.get('/board/my', {params});

// 帖子详情
export const getBoardDetail = (id) => request.get(`/board/${id}`);
