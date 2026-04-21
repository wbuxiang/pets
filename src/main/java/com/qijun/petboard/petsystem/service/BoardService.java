package com.qijun.petboard.petsystem.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.qijun.petboard.petsystem.entity.Board;

/**
 * 寄养看板 Service 接口
 */
public interface BoardService extends IService<Board> {

    /**
     * 用户发布"找寄养"帖子
     *
     * @param board  帖子信息
     * @param userId 当前用户ID
     * @return 发布成功的帖子
     */
    Board publishNeedBoarding(Board board, Long userId);

    /**
     * 商家发布"提供寄养"帖子
     *
     * @param board      帖子信息
     * @param merchantId 商家ID
     * @return 发布成功的帖子
     */
    Board publishOfferBoarding(Board board, Long merchantId);

    /**
     * 用户/商家修改自己的帖子
     *
     * @param board  帖子信息
     * @param userId 当前用户ID
     * @return 是否成功
     */
    boolean updateBoard(Board board, Long userId);

    /**
     * 用户/商家删除自己的帖子
     *
     * @param boardId 帖子ID
     * @param userId  当前用户ID
     * @return 是否成功
     */
    boolean deleteBoard(Long boardId, Long userId);

    /**
     * 公开查询寄养帖子列表（分页）
     *
     * @param boardType 帖子类型：0-找寄养，1-提供寄养
     * @param petType   宠物类型
     * @param province  省份
     * @param city      城市
     * @param pageNum   页码
     * @param pageSize  每页条数
     * @return 分页结果
     */
    IPage<Board> listPublicBoards(Integer boardType, Integer petType, String province, String city, int pageNum, int pageSize);

    /**
     * 查询我的帖子列表（分页）
     *
     * @param userId   用户ID
     * @param pageNum  页码
     * @param pageSize 每页条数
     * @return 分页结果
     */
    IPage<Board> listMyBoards(Long userId, int pageNum, int pageSize);

    /**
     * 帖子详情（增加浏览量）
     *
     * @param boardId 帖子ID
     * @return 帖子详情
     */
    Board getBoardDetail(Long boardId);
}
