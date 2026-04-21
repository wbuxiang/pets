package com.qijun.petboard.petsystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.qijun.petboard.petsystem.entity.Employee;
import com.qijun.petboard.petsystem.mapper.EmployeeMapper;
import com.qijun.petboard.petsystem.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 员工服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeMapper employeeMapper;

    @Override
    public Employee addEmployee(Employee employee) {
        employee.setStatus(1); // 在职
        employee.setCurrentLoad(0);
        if (employee.getMaxLoad() == null) {
            employee.setMaxLoad(10); // 默认最大负载
        }
        employee.setHireDate(LocalDateTime.now());
        employeeMapper.insert(employee);

        log.info("添加员工成功，employeeId={}, name={}, merchantId={}",
                employee.getId(), employee.getName(), employee.getMerchantId());
        return employee;
    }

    @Override
    public Employee updateEmployee(Employee employee) {
        Employee existing = employeeMapper.selectById(employee.getId());
        if (existing == null) {
            throw new RuntimeException("员工不存在");
        }

        employeeMapper.updateById(employee);
        log.info("更新员工信息成功，employeeId={}", employee.getId());
        return employee;
    }

    @Override
    public void deleteEmployee(Long employeeId) {
        Employee employee = employeeMapper.selectById(employeeId);
        if (employee == null) {
            throw new RuntimeException("员工不存在");
        }

        employee.setStatus(0); // 离职
        employeeMapper.updateById(employee);

        log.info("员工离职，employeeId={}, name={}", employeeId, employee.getName());
    }

    @Override
    public Employee getEmployeeById(Long employeeId) {
        Employee employee = employeeMapper.selectById(employeeId);
        if (employee == null) {
            throw new RuntimeException("员工不存在");
        }
        return employee;
    }

    @Override
    public Page<Employee> getMerchantEmployees(Long merchantId, int current, int size) {
        Page<Employee> page = new Page<>(current, size);
        LambdaQueryWrapper<Employee> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Employee::getMerchantId, merchantId)
                .eq(Employee::getStatus, 1) // 只查询在职员工
                .orderByAsc(Employee::getCurrentLoad); // 按负载排序

        return employeeMapper.selectPage(page, wrapper);
    }

    @Override
    public List<Employee> getAvailableEmployees(Long merchantId) {
        LambdaQueryWrapper<Employee> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Employee::getMerchantId, merchantId)
                .eq(Employee::getStatus, 1)
                .orderByAsc(Employee::getCurrentLoad); // 负载低的优先

        // 在应用层过滤负载未满的员工（MyBatis-Plus不支持字段间比较）
        return employeeMapper.selectList(wrapper).stream()
                .filter(emp -> emp.getCurrentLoad() < emp.getMaxLoad())
                .collect(Collectors.toList());
    }

    @Override
    public void assignOrderToEmployee(Long employeeId, Long orderId) {
        Employee employee = employeeMapper.selectById(employeeId);
        if (employee == null) {
            throw new RuntimeException("员工不存在");
        }

        if (employee.getCurrentLoad() >= employee.getMaxLoad()) {
            throw new RuntimeException("该员工负载已满，无法分配订单");
        }

        employee.setCurrentLoad(employee.getCurrentLoad() + 1);
        employeeMapper.updateById(employee);

        log.info("分配订单给员工，employeeId={}, orderId={}, 当前负载={}/{}",
                employeeId, orderId, employee.getCurrentLoad(), employee.getMaxLoad());
    }

    @Override
    public Map<String, Object> getEmployeeLoadStats(Long merchantId) {
        LambdaQueryWrapper<Employee> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Employee::getMerchantId, merchantId)
                .eq(Employee::getStatus, 1);

        List<Employee> employees = employeeMapper.selectList(wrapper);

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalEmployees", employees.size());
        stats.put("totalLoad", employees.stream().mapToInt(Employee::getCurrentLoad).sum());
        stats.put("avgLoad", employees.isEmpty() ? 0 :
                employees.stream().mapToInt(Employee::getCurrentLoad).average().orElse(0));

        // 按职位统计
        Map<Integer, Long> positionStats = employees.stream()
                .collect(Collectors.groupingBy(Employee::getPosition, Collectors.counting()));
        stats.put("positionStats", positionStats);

        log.info("查询员工负载统计，merchantId={}, total={}", merchantId, employees.size());
        return stats;
    }
}
