package com.workbox.myapp.department.mapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import com.workbox.myapp.department.model.Department;
import com.workbox.myapp.department.model.DepartmentSummary;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mybatis.spring.boot.test.autoconfigure.MybatisTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.jdbc.Sql;

@MybatisTest
@Sql("/department-mapper-test.sql")
class DepartmentMapperTest {

    @Autowired
    private DepartmentMapper departmentMapper;

    @Test
    void findAllReturnsDepartmentsOrderedByName() {
        List<Department> departments = departmentMapper.findAll();

        assertThat(departments).hasSize(3);
        assertThat(departments).extracting(Department::getName)
                .containsExactly("Engineering", "HR", "Sales");
        assertThat(departments.get(0).getId()).isNotNull();
    }

    @Test
    void summaryAggregatesPerDepartmentOrderedByTotalDesc() {
        List<DepartmentSummary> summaries = departmentMapper.summary();

        assertThat(summaries).hasSize(3);
        assertThat(summaries).extracting(DepartmentSummary::getDepartment)
                .containsExactly("Engineering", "HR", "Sales");

        DepartmentSummary engineering = summaries.get(0);
        assertThat(engineering.getTotalEmployees()).isEqualTo(3);
        assertThat(engineering.getActiveEmployees()).isEqualTo(2);
        assertThat(engineering.getAvgSalary()).isCloseTo(90000.0, within(0.0001));
        assertThat(engineering.getAvgPerformance()).isCloseTo(4.0, within(0.0001));
        assertThat(engineering.getAvgYearsOfService()).isCloseTo(3.0, within(0.0001));

        DepartmentSummary hr = summaries.get(1);
        assertThat(hr.getTotalEmployees()).isEqualTo(2);
        assertThat(hr.getActiveEmployees()).isEqualTo(1);
        assertThat(hr.getAvgSalary()).isCloseTo(59000.0, within(0.0001));
        assertThat(hr.getAvgPerformance()).isCloseTo(4.1, within(0.0001));
        assertThat(hr.getAvgYearsOfService()).isCloseTo(2.0, within(0.0001));

        DepartmentSummary sales = summaries.get(2);
        assertThat(sales.getTotalEmployees()).isEqualTo(1);
        assertThat(sales.getActiveEmployees()).isEqualTo(1);
        assertThat(sales.getAvgSalary()).isCloseTo(65000.0, within(0.0001));
    }
}
