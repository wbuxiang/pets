package com.qijun.petboard.petsystem.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.qijun.petboard.petsystem.common.Result;
import com.qijun.petboard.petsystem.entity.Employee;
import com.qijun.petboard.petsystem.entity.Merchant;
import com.qijun.petboard.petsystem.mapper.MerchantMapper;
import com.qijun.petboard.petsystem.service.EmployeeService;
import com.qijun.petboard.petsystem.util.JwtUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 商家端-员工管理控制器
 */
@Tag(name = "商家端-员工管理")
@RestController
@RequestMapping("/api/merchant/employee")
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService employeeService;
    private final JwtUtil jwtUtil;
    private final MerchantMapper merchantMapper;

    @Operation(summary = "添加员工")
    @PostMapping
    public Result<Employee> addEmployee(@RequestBody Employee employee, HttpServletRequest request) {
        Long userId = jwtUtil.getUserIdFromRequest(request);
        Merchant merchant = merchantMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Merchant>()
                        .eq(Merchant::getUserId, userId));
        if (merchant == null) {
            return Result.error("商家信息不存在");
        }
        employee.setMerchantId(merchant.getId());
        return Result.ok(employeeService.addEmployee(employee));
    }

    @Operation(summary = "更新员工信息")
    @PutMapping
    public Result<Employee> updateEmployee(@RequestBody Employee employee) {
        return Result.ok(employeeService.updateEmployee(employee));
    }

    @Operation(summary = "员工离职")
    @DeleteMapping("/{employeeId}")
    public Result<Void> deleteEmployee(@PathVariable Long employeeId) {
        employeeService.deleteEmployee(employeeId);
        return Result.ok();
    }

    @Operation(summary = "查询员工列表")
    @GetMapping("/list")
    public Result<Page<Employee>> getEmployees(
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int size,
            HttpServletRequest request) {
        Long userId = jwtUtil.getUserIdFromRequest(request);
        Merchant merchant = merchantMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Merchant>()
                        .eq(Merchant::getUserId, userId));
        if (merchant == null) {
            return Result.error("商家信息不存在");
        }
        return Result.ok(employeeService.getMerchantEmployees(merchant.getId(), current, size));
    }

    @Operation(summary = "查询可用员工（负载均衡）")
    @GetMapping("/available")
    public Result<List<Employee>> getAvailableEmployees(HttpServletRequest request) {
        Long userId = jwtUtil.getUserIdFromRequest(request);
        Merchant merchant = merchantMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Merchant>()
                        .eq(Merchant::getUserId, userId));
        if (merchant == null) {
            return Result.error("商家信息不存在");
        }
        return Result.ok(employeeService.getAvailableEmployees(merchant.getId()));
    }

    @Operation(summary = "分配订单给员工")
    @PostMapping("/assign")
    public Result<Void> assignOrder(
            @RequestParam Long employeeId,
            @RequestParam Long orderId) {
        employeeService.assignOrderToEmployee(employeeId, orderId);
        return Result.ok();
    }

    @Operation(summary = "员工负载统计")
    @GetMapping("/stats")
    public Result<Map<String, Object>> getLoadStats(HttpServletRequest request) {
        Long userId = jwtUtil.getUserIdFromRequest(request);
        Merchant merchant = merchantMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Merchant>()
                        .eq(Merchant::getUserId, userId));
        if (merchant == null) {
            return Result.error("商家信息不存在");
        }
        return Result.ok(employeeService.getEmployeeLoadStats(merchant.getId()));
    }
}
