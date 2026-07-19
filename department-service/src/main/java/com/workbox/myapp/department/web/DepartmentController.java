package com.workbox.myapp.department.web;

import com.workbox.myapp.department.model.Department;
import com.workbox.myapp.department.model.DepartmentSummary;
import com.workbox.myapp.department.service.DepartmentService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/departments")
public class DepartmentController {

    private final DepartmentService departmentService;

    public DepartmentController(DepartmentService departmentService) {
        this.departmentService = departmentService;
    }

    @GetMapping
    public List<Department> getDepartments() {
        return departmentService.findAll();
    }

    @GetMapping("/summary")
    public List<DepartmentSummary> getDepartmentSummary() {
        return departmentService.summary();
    }
}
