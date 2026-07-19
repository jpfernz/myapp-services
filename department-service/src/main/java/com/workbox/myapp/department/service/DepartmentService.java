package com.workbox.myapp.department.service;

import com.workbox.myapp.department.mapper.DepartmentMapper;
import com.workbox.myapp.department.model.Department;
import com.workbox.myapp.department.model.DepartmentSummary;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class DepartmentService {

    private final DepartmentMapper departmentMapper;

    public DepartmentService(DepartmentMapper departmentMapper) {
        this.departmentMapper = departmentMapper;
    }

    public List<Department> findAll() {
        return departmentMapper.findAll();
    }

    public List<DepartmentSummary> summary() {
        return departmentMapper.summary();
    }
}
