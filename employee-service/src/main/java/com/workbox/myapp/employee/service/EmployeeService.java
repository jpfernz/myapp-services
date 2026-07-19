package com.workbox.myapp.employee.service;

import com.workbox.myapp.employee.EmployeeNotFoundException;
import com.workbox.myapp.employee.mapper.EmployeeMapper;
import com.workbox.myapp.employee.model.Employee;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class EmployeeService {

    private final EmployeeMapper employeeMapper;

    public EmployeeService(EmployeeMapper employeeMapper) {
        this.employeeMapper = employeeMapper;
    }

    @Transactional(readOnly = true)
    public List<Employee> findAll() {
        return employeeMapper.findAll();
    }

    @Transactional(readOnly = true)
    public Employee findById(Long id) {
        Employee employee = employeeMapper.findById(id);
        if (employee == null) {
            throw new EmployeeNotFoundException(id);
        }
        return employee;
    }

    public Employee create(Employee employee) {
        employee.setId(null);
        employeeMapper.insert(employee);
        return employee;
    }

    public Employee update(Long id, Employee employee) {
        employee.setId(id);
        if (employeeMapper.update(employee) == 0) {
            throw new EmployeeNotFoundException(id);
        }
        return employee;
    }

    public void delete(Long id) {
        if (employeeMapper.deleteById(id) == 0) {
            throw new EmployeeNotFoundException(id);
        }
    }
}
