package com.workbox.myapp.employee.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import com.workbox.myapp.employee.model.Employee;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mybatis.spring.boot.test.autoconfigure.MybatisTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.jdbc.Sql;

@MybatisTest
@Sql("/employee-test-schema.sql")
class EmployeeMapperTest {

    @Autowired
    private EmployeeMapper employeeMapper;

    private Employee newEmployee() {
        Employee employee = new Employee();
        employee.setFirstName("New");
        employee.setLastName("Hire");
        employee.setEmail("new.hire@company.com");
        employee.setDepartment("IT");
        employee.setPosition("Analyst");
        employee.setSalary(50000d);
        employee.setHireDate(LocalDate.of(2024, 1, 2));
        employee.setStatus("Active");
        employee.setYearsOfService(0);
        employee.setPerformance(3.9);
        return employee;
    }

    @Test
    void findAllReturnsSeededRowsOrderedById() {
        List<Employee> employees = employeeMapper.findAll();

        assertThat(employees).hasSize(2);
        assertThat(employees.get(0).getId()).isEqualTo(1L);
        assertThat(employees.get(0).getFirstName()).isEqualTo("John");
        assertThat(employees.get(0).getHireDate()).isEqualTo(LocalDate.of(2019, 3, 15));
        assertThat(employees.get(0).getYearsOfService()).isEqualTo(5);
        assertThat(employees.get(0).getPerformance()).isEqualTo(4.5);
        assertThat(employees.get(1).getId()).isEqualTo(2L);
    }

    @Test
    void findByIdReturnsRowOrNull() {
        Employee employee = employeeMapper.findById(2L);

        assertThat(employee).isNotNull();
        assertThat(employee.getEmail()).isEqualTo("jane.smith@company.com");
        assertThat(employee.getDepartment()).isEqualTo("Marketing");
        assertThat(employee.getPosition()).isEqualTo("Marketing Manager");

        assertThat(employeeMapper.findById(999L)).isNull();
    }

    @Test
    void insertPopulatesGeneratedKey() {
        Employee employee = newEmployee();

        int rows = employeeMapper.insert(employee);

        assertThat(rows).isEqualTo(1);
        assertThat(employee.getId()).isNotNull();

        Employee reloaded = employeeMapper.findById(employee.getId());
        assertThat(reloaded.getEmail()).isEqualTo("new.hire@company.com");
        assertThat(reloaded.getHireDate()).isEqualTo(LocalDate.of(2024, 1, 2));
    }

    @Test
    void updateModifiesRowAndReportsCount() {
        Employee employee = employeeMapper.findById(1L);
        employee.setSalary(120000d);
        employee.setStatus("On Leave");

        assertThat(employeeMapper.update(employee)).isEqualTo(1);

        Employee reloaded = employeeMapper.findById(1L);
        assertThat(reloaded.getSalary()).isEqualTo(120000d);
        assertThat(reloaded.getStatus()).isEqualTo("On Leave");

        employee.setId(999L);
        assertThat(employeeMapper.update(employee)).isZero();
    }

    @Test
    void deleteByIdRemovesRowAndReportsCount() {
        assertThat(employeeMapper.deleteById(1L)).isEqualTo(1);
        assertThat(employeeMapper.findById(1L)).isNull();
        assertThat(employeeMapper.deleteById(1L)).isZero();
    }
}
