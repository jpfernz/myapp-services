package com.workbox.myapp.employee.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.workbox.myapp.employee.EmployeeNotFoundException;
import com.workbox.myapp.employee.mapper.EmployeeMapper;
import com.workbox.myapp.employee.model.Employee;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock
    private EmployeeMapper employeeMapper;

    private EmployeeService employeeService;

    @BeforeEach
    void setUp() {
        employeeService = new EmployeeService(employeeMapper);
    }

    private Employee employee(Long id) {
        Employee employee = new Employee();
        employee.setId(id);
        employee.setFirstName("John");
        employee.setLastName("Doe");
        employee.setEmail("john.doe@company.com");
        employee.setDepartment("Engineering");
        return employee;
    }

    @Test
    void findAllDelegatesToMapper() {
        List<Employee> employees = List.of(employee(1L), employee(2L));
        when(employeeMapper.findAll()).thenReturn(employees);

        assertThat(employeeService.findAll()).isEqualTo(employees);
    }

    @Test
    void findByIdReturnsEmployee() {
        Employee employee = employee(1L);
        when(employeeMapper.findById(1L)).thenReturn(employee);

        assertThat(employeeService.findById(1L)).isSameAs(employee);
    }

    @Test
    void findByIdThrowsWhenMissing() {
        when(employeeMapper.findById(99L)).thenReturn(null);

        assertThatThrownBy(() -> employeeService.findById(99L))
                .isInstanceOf(EmployeeNotFoundException.class);
    }

    @Test
    void createClearsIncomingIdAndReturnsEntity() {
        Employee employee = employee(42L);

        Employee created = employeeService.create(employee);

        assertThat(created).isSameAs(employee);
        verify(employeeMapper).insert(employee);
        // id is null when handed to the mapper; the DB identity assigns the real one
        assertThat(created.getId()).isNull();
    }

    @Test
    void updateSetsPathIdOnEntity() {
        Employee employee = employee(null);
        when(employeeMapper.update(any(Employee.class))).thenReturn(1);

        Employee updated = employeeService.update(7L, employee);

        assertThat(updated.getId()).isEqualTo(7L);
        verify(employeeMapper).update(employee);
    }

    @Test
    void updateThrowsWhenMissing() {
        when(employeeMapper.update(any(Employee.class))).thenReturn(0);

        assertThatThrownBy(() -> employeeService.update(99L, employee(null)))
                .isInstanceOf(EmployeeNotFoundException.class);
    }

    @Test
    void deleteDelegatesToMapper() {
        when(employeeMapper.deleteById(1L)).thenReturn(1);

        employeeService.delete(1L);

        verify(employeeMapper).deleteById(1L);
    }

    @Test
    void deleteThrowsWhenMissing() {
        when(employeeMapper.deleteById(99L)).thenReturn(0);

        assertThatThrownBy(() -> employeeService.delete(99L))
                .isInstanceOf(EmployeeNotFoundException.class);
    }
}
