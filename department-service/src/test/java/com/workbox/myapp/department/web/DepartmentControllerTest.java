package com.workbox.myapp.department.web;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.workbox.myapp.department.model.Department;
import com.workbox.myapp.department.model.DepartmentSummary;
import com.workbox.myapp.department.service.DepartmentService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(DepartmentController.class)
class DepartmentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DepartmentService departmentService;

    @Test
    void getDepartmentsReturnsList() throws Exception {
        Department engineering = new Department();
        engineering.setId(1L);
        engineering.setName("Engineering");
        Department hr = new Department();
        hr.setId(2L);
        hr.setName("HR");
        when(departmentService.findAll()).thenReturn(List.of(engineering, hr));

        mockMvc.perform(get("/departments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("Engineering"))
                .andExpect(jsonPath("$[1].name").value("HR"));
    }

    @Test
    void getDepartmentSummaryReturnsAggregates() throws Exception {
        DepartmentSummary summary = new DepartmentSummary();
        summary.setDepartment("Engineering");
        summary.setTotalEmployees(5);
        summary.setActiveEmployees(4);
        summary.setAvgSalary(92600.0);
        summary.setAvgPerformance(4.52);
        summary.setAvgYearsOfService(4.4);
        when(departmentService.summary()).thenReturn(List.of(summary));

        mockMvc.perform(get("/departments/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].department").value("Engineering"))
                .andExpect(jsonPath("$[0].totalEmployees").value(5))
                .andExpect(jsonPath("$[0].activeEmployees").value(4))
                .andExpect(jsonPath("$[0].avgSalary").value(92600.0))
                .andExpect(jsonPath("$[0].avgPerformance").value(4.52))
                .andExpect(jsonPath("$[0].avgYearsOfService").value(4.4));
    }
}
