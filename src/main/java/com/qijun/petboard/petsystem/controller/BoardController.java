package com.qijun.petboard.petsystem.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.qijun.petboard.petsystem.common.Result;
import com.qijun.petboard.petsystem.entity.Board;
import com.qijun.petboard.petsystem.service.BoardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/**
 * 寄养看板 Controller
 */
@Tag(name = "寄养看板", description = "发布/查询寄养需求与提供帖子的接口")
@RestController
@RequestMapping("/api/board")
public class BoardController {

    @Autowired
    private BoardService boardService;

    /**
     * 获取当前用户ID
     */
    private Long getCurrentUserId(Authentication authentication) {
        return Long.parseLong(authentication.getName());
    }

    /**
     * 用户发布"找寄养"
     */
    @Operation(summary = "发布找寄养", description = "普通用户发布寄养需求")
    @PostMapping("/need")
    public Result<Board> publishNeedBoarding(@RequestBody Board board, Authentication authentication) {
        Board result = boardService.publishNeedBoarding(board, getCurrentUserId(authentication));
        return Result.success(result);
    }

    /**
     * 商家发布"提供寄养"
     */
    @Operation(summary = "发布提供寄养", description = "商家发布寄养服务帖子")
    @PostMapping("/offer")
    public Result<Board> publishOfferBoarding(@RequestBody Board board, Authentication authentication) {
        // 实际应从 merchant 表获取 merchantId，这里简化用 userId 代替
        Board result = boardService.publishOfferBoarding(board, getCurrentUserId(authentication));
        return Result.success(result);
    }

    /**
     * 修改帖子
     */
    @Operation(summary = "修改帖子", description = "修改自己发布的帖子")
    @PutMapping
    public Result<Void> updateBoard(@RequestBody Board board, Authentication authentication) {
        boolean success = boardService.updateBoard(board, getCurrentUserId(authentication));
        return success ? Result.success() : Result.error("修改失败");
    }

    /**
     * 删除帖子
     */
    @Operation(summary = "删除帖子", description = "删除自己发布的帖子")
    @DeleteMapping("/{id}")
    public Result<Void> deleteBoard(@PathVariable Long id, Authentication authentication) {
        boolean success = boardService.deleteBoard(id, getCurrentUserId(authentication));
        return success ? Result.success() : Result.error("删除失败");
    }

    /**
     * 公开查询帖子列表（分页）
     */
    @Operation(summary = "公开查询帖子", description = "按类型/宠物/地区筛选帖子，无需登录")
    @GetMapping("/public")
    public Result<IPage<Board>> listPublicBoards(
            @RequestParam(required = false) Integer boardType,
            @RequestParam(required = false) Integer petType,
            @RequestParam(required = false) String province,
            @RequestParam(required = false) String city,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        IPage<Board> page = boardService.listPublicBoards(boardType, petType, province, city, pageNum, pageSize);
        return Result.success(page);
    }

    /**
     * 我的帖子列表（分页）
     */
    @Operation(summary = "我的帖子", description = "查询当前用户发布的帖子")
    @GetMapping("/my")
    public Result<IPage<Board>> listMyBoards(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            Authentication authentication) {
        IPage<Board> page = boardService.listMyBoards(getCurrentUserId(authentication), pageNum, pageSize);
        return Result.success(page);
    }

    /**
     * 帖子详情
     */
    @Operation(summary = "帖子详情", description = "查询帖子详情，自动增加浏览量")
    @GetMapping("/{id}")
    public Result<Board> getBoardDetail(@PathVariable Long id) {
        Board board = boardService.getBoardDetail(id);
        return Result.success(board);
    }
}
