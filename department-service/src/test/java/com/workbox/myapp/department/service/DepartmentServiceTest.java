package com.workbox.myapp.department.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.workbox.myapp.department.mapper.DepartmentMapper;
import com.workbox.myapp.department.model.Department;
import com.workbox.myapp.department.model.DepartmentSummary;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DepartmentServiceTest {

    @Mock
    private DepartmentMapper departmentMapper;

    private DepartmentService departmentService;

    @BeforeEach
    void setUp() {
        departmentService = new DepartmentService(departmentMapper);
    }

    @Test
    void findAllDelegatesToMapper() {
        Department department = new Department();
        department.setId(1L);
        department.setName("Engineering");
        when(departmentMapper.findAll()).thenReturn(List.of(department));

        List<Department> result = departmentService.findAll();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getName()).isEqualTo("Engineering");
        verify(departmentMapper).findAll();
    }

    @Test
    void summaryDelegatesToMapper() {
        DepartmentSummary summary = new DepartmentSummary();
        summary.setDepartment("Engineering");
        summary.setTotalEmployees(5);
        when(departmentMapper.summary()).thenReturn(List.of(summary));

        List<DepartmentSummary> result = departmentService.summary();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getDepartment()).isEqualTo("Engineering");
        assertThat(result.get(0).getTotalEmployees()).isEqualTo(5);
        verify(departmentMapper).summary();
    }
}
