package com.qijun.petboard.petsystem.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.qijun.petboard.petsystem.common.Result;
import com.qijun.petboard.petsystem.entity.Pet;
import com.qijun.petboard.petsystem.service.PetService;
import com.qijun.petboard.petsystem.util.JwtUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 用户端宠物管理控制器
 */
@Tag(name = "用户端-宠物管理")
@RestController
@RequestMapping("/api/pet")
@RequiredArgsConstructor
public class PetController {

    private final PetService petService;
    private final JwtUtil jwtUtil;

    @Operation(summary = "添加宠物")
    @PostMapping
    public Result<Pet> addPet(@RequestBody Pet pet, HttpServletRequest request) {
        Long userId = jwtUtil.getUserIdFromRequest(request);
        pet.setUserId(userId);
        return Result.ok(petService.addPet(pet));
    }

    @Operation(summary = "删除宠物")
    @DeleteMapping("/{petId}")
    public Result<Void> deletePet(@PathVariable Long petId, HttpServletRequest request) {
        Long userId = jwtUtil.getUserIdFromRequest(request);
        petService.deletePet(petId, userId);
        return Result.ok();
    }

    @Operation(summary = "更新宠物信息")
    @PutMapping
    public Result<Pet> updatePet(@RequestBody Pet pet, HttpServletRequest request) {
        Long userId = jwtUtil.getUserIdFromRequest(request);
        return Result.ok(petService.updatePet(pet, userId));
    }

    @Operation(summary = "查询宠物详情")
    @GetMapping("/{petId}")
    public Result<Pet> getPetById(@PathVariable Long petId) {
        return Result.ok(petService.getPetById(petId));
    }

    @Operation(summary = "分页查询我的宠物列表")
    @GetMapping("/my")
    public Result<Page<Pet>> getMyPets(
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int size,
            HttpServletRequest request) {
        Long userId = jwtUtil.getUserIdFromRequest(request);
        return Result.ok(petService.getMyPets(userId, current, size));
    }
}
