package com.qijun.petboard.petsystem.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.qijun.petboard.petsystem.entity.Employee;

import java.util.List;
import java.util.Map;

/**
 * 员工服务接口
 */
public interface EmployeeService {

    /**
     * 添加员工
     */
    Employee addEmployee(Employee employee);

    /**
     * 更新员工信息
     */
    Employee updateEmployee(Employee employee);

    /**
     * 删除员工（离职）
     */
    void deleteEmployee(Long employeeId);

    /**
     * 查询员工详情
     */
    Employee getEmployeeById(Long employeeId);

    /**
     * 分页查询商家员工列表
     */
    Page<Employee> getMerchantEmployees(Long merchantId, int current, int size);

    /**
     * 查询可用员工（负载均衡）
     */
    List<Employee> getAvailableEmployees(Long merchantId);

    /**
     * 分配订单给员工
     */
    void assignOrderToEmployee(Long employeeId, Long orderId);

    /**
     * 获取员工负载统计
     */
    Map<String, Object> getEmployeeLoadStats(Long merchantId);
}
