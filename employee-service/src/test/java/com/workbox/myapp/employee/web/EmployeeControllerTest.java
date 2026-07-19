package com.workbox.myapp.employee.web;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.workbox.myapp.employee.EmployeeNotFoundException;
import com.workbox.myapp.employee.model.Employee;
import com.workbox.myapp.employee.service.EmployeeService;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(EmployeeController.class)
class EmployeeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EmployeeService employeeService;

    private Employee employee(Long id) {
        Employee employee = new Employee();
        employee.setId(id);
        employee.setFirstName("John");
        employee.setLastName("Doe");
        employee.setEmail("john.doe@company.com");
        employee.setDepartment("Engineering");
        employee.setPosition("Senior Developer");
        employee.setSalary(95000d);
        employee.setHireDate(LocalDate.of(2019, 3, 15));
        employee.setStatus("Active");
        employee.setYearsOfService(5);
        employee.setPerformance(4.5);
        return employee;
    }

    @Test
    void getEmployeesReturnsList() throws Exception {
        when(employeeService.findAll()).thenReturn(List.of(employee(1L), employee(2L)));

        mockMvc.perform(get("/employees"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].hireDate").value("2019-03-15"));
    }

    @Test
    void getEmployeeReturnsOne() throws Exception {
        when(employeeService.findById(1L)).thenReturn(employee(1L));

        mockMvc.perform(get("/employees/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.firstName").value("John"));
    }

    @Test
    void getEmployeeReturns404WhenMissing() throws Exception {
        when(employeeService.findById(99L)).thenThrow(new EmployeeNotFoundException(99L));

        mockMvc.perform(get("/employees/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void postCreatesEmployee() throws Exception {
        when(employeeService.create(any(Employee.class))).thenAnswer(invocation -> {
            Employee created = invocation.getArgument(0);
            created.setId(17L);
            return created;
        });

        mockMvc.perform(post("/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"firstName":"New","lastName":"Hire","email":"new.hire@company.com",
                                 "department":"IT","position":"Analyst","salary":50000,
                                 "hireDate":"2024-01-02","status":"Active","yearsOfService":0,"performance":0}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(17))
                .andExpect(jsonPath("$.hireDate").value("2024-01-02"));
    }

    @Test
    void postAcceptsIsoTimestampHireDate() throws Exception {
        // the add-employee modal sends a full ISO timestamp, not a plain date
        when(employeeService.create(any(Employee.class))).thenAnswer(invocation -> {
            Employee created = invocation.getArgument(0);
            created.setId(18L);
            return created;
        });

        mockMvc.perform(post("/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"firstName":"Des","lastName":"Turner","email":"desturner@email.com",
                                 "department":"HR","hireDate":"2025-11-01T20:31:57.371Z"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(18))
                .andExpect(jsonPath("$.hireDate").value("2025-11-01"));
    }

    @Test
    void putUpdatesEmployee() throws Exception {
        when(employeeService.update(eq(1L), any(Employee.class)))
                .thenAnswer(invocation -> {
                    Employee updated = invocation.getArgument(1);
                    updated.setId(1L);
                    return updated;
                });

        mockMvc.perform(put("/employees/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"firstName":"John","lastName":"Doe","email":"john.doe@company.com",
                                 "department":"Engineering","salary":99000}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.salary").value(99000));
    }

    @Test
    void putReturns404WhenMissing() throws Exception {
        when(employeeService.update(eq(99L), any(Employee.class)))
                .thenThrow(new EmployeeNotFoundException(99L));

        mockMvc.perform(put("/employees/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"firstName\":\"X\",\"lastName\":\"Y\"}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteReturns200() throws Exception {
        mockMvc.perform(delete("/employees/1"))
                .andExpect(status().isOk());
    }

    @Test
    void deleteReturns404WhenMissing() throws Exception {
        doThrow(new EmployeeNotFoundException(99L)).when(employeeService).delete(99L);

        mockMvc.perform(delete("/employees/99"))
                .andExpect(status().isNotFound());
    }
}
