package com.qijun.petboard.petsystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qijun.petboard.petsystem.entity.Board;
import com.qijun.petboard.petsystem.mapper.BoardMapper;
import com.qijun.petboard.petsystem.service.BoardService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 寄养看板 Service 实现类
 */
@Slf4j
@Service
public class BoardServiceImpl extends ServiceImpl<BoardMapper, Board> implements BoardService {

    @Override
    public Board publishNeedBoarding(Board board, Long userId) {
        board.setUserId(userId);
        board.setBoardType(0); // 找寄养
        board.setStatus(1);
        board.setAuditStatus(0); // 待审核
        board.setViews(0);
        board.setContacts(0);
        board.setTop(0);
        board.setCreateTime(LocalDateTime.now());
        board.setUpdateTime(LocalDateTime.now());
        baseMapper.insert(board);
        log.info("用户 [{}] 发布找寄养帖子，标题: {}", userId, board.getTitle());
        return board;
    }

    @Override
    public Board publishOfferBoarding(Board board, Long merchantId) {
        board.setMerchantId(merchantId);
        board.setBoardType(1); // 提供寄养
        board.setStatus(1);
        board.setAuditStatus(0); // 待审核
        board.setViews(0);
        board.setContacts(0);
        board.setTop(0);
        board.setCreateTime(LocalDateTime.now());
        board.setUpdateTime(LocalDateTime.now());
        baseMapper.insert(board);
        log.info("商家 [{}] 发布提供寄养帖子，标题: {}", merchantId, board.getTitle());
        return board;
    }

    @Override
    public boolean updateBoard(Board board, Long userId) {
        Board existing = baseMapper.selectById(board.getId());
        if (existing == null) {
            throw new RuntimeException("帖子不存在");
        }
        // 校验归属
        if (!isOwner(existing, userId)) {
            throw new RuntimeException("无权修改此帖子");
        }
        board.setUpdateTime(LocalDateTime.now());
        boolean success = baseMapper.updateById(board) > 0;
        if (success) {
            log.info("用户 [{}] 修改帖子成功，帖子ID: {}", userId, board.getId());
        }
        return success;
    }

    @Override
    public boolean deleteBoard(Long boardId, Long userId) {
        Board existing = baseMapper.selectById(boardId);
        if (existing == null) {
            throw new RuntimeException("帖子不存在");
        }
        if (!isOwner(existing, userId)) {
            throw new RuntimeException("无权删除此帖子");
        }
        boolean success = baseMapper.deleteById(boardId) > 0;
        if (success) {
            log.info("用户 [{}] 删除帖子成功，帖子ID: {}", userId, boardId);
        }
        return success;
    }

    @Override
    public IPage<Board> listPublicBoards(Integer boardType, Integer petType, String province, String city, int pageNum, int pageSize) {
        LambdaQueryWrapper<Board> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Board::getAuditStatus, 1) // 已通过
                .eq(Board::getStatus, 1) // 进行中
        ;
        if (boardType != null) {
            queryWrapper.eq(Board::getBoardType, boardType);
        }
        if (petType != null) {
            queryWrapper.eq(Board::getPetType, petType);
        }
        if (province != null && !province.isEmpty()) {
            queryWrapper.eq(Board::getProvince, province);
        }
        if (city != null && !city.isEmpty()) {
            queryWrapper.eq(Board::getCity, city);
        }
        queryWrapper.orderByDesc(Board::getTop)
                .orderByDesc(Board::getCreateTime);
        log.debug("公开查询寄养帖子，boardType: {}, petType: {}, 省份: {}, 城市: {}", boardType, petType, province, city);
        return baseMapper.selectPage(new Page<>(pageNum, pageSize), queryWrapper);
    }

    @Override
    public IPage<Board> listMyBoards(Long userId, int pageNum, int pageSize) {
        LambdaQueryWrapper<Board> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Board::getUserId, userId)
                .orderByDesc(Board::getCreateTime);
        log.debug("查询用户 [{}] 的帖子列表", userId);
        return baseMapper.selectPage(new Page<>(pageNum, pageSize), queryWrapper);
    }

    @Override
    public Board getBoardDetail(Long boardId) {
        Board board = baseMapper.selectById(boardId);
        if (board == null) {
            throw new RuntimeException("帖子不存在");
        }
        // 增加浏览量
        board.setViews(board.getViews() + 1);
        baseMapper.updateById(board);
        return board;
    }

    /**
     * 校验是否为帖子所有者
     */
    private boolean isOwner(Board board, Long userId) {
        if (board.getUserId() != null && board.getUserId().equals(userId)) {
            return true;
        }
        // 商家的帖子可能通过 merchantId 关联，需要额外逻辑（此处简化处理）
        return board.getUserId() != null && board.getUserId().equals(userId);
    }
}
