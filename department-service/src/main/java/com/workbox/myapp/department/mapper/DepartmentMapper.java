package com.workbox.myapp.department.mapper;

import com.workbox.myapp.department.model.Department;
import com.workbox.myapp.department.model.DepartmentSummary;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface DepartmentMapper {

    @Select("SELECT ID, NAME FROM DEPARTMENTS ORDER BY NAME")
    List<Department> findAll();

    @Select("SELECT DEPARTMENT, COUNT(*) AS TOTAL_EMPLOYEES, "
            + "SUM(CASE WHEN STATUS = 'Active' THEN 1 ELSE 0 END) AS ACTIVE_EMPLOYEES, "
            + "AVG(SALARY) AS AVG_SALARY, AVG(PERFORMANCE) AS AVG_PERFORMANCE, "
            + "AVG(YEARS_OF_SERVICE) AS AVG_YEARS_OF_SERVICE "
            + "FROM EMPLOYEES_V GROUP BY DEPARTMENT "
            + "ORDER BY TOTAL_EMPLOYEES DESC, DEPARTMENT")
    List<DepartmentSummary> summary();
}
