package com.workbox.myapp.employee.mapper;

import com.workbox.myapp.employee.model.Employee;
import java.util.List;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface EmployeeMapper {

    String COLUMNS = "ID, FIRST_NAME, LAST_NAME, EMAIL, DEPARTMENT, POSITION, SALARY, HIRE_DATE, STATUS, YEARS_OF_SERVICE, PERFORMANCE";

    @Select("SELECT " + COLUMNS + " FROM EMPLOYEES ORDER BY ID")
    List<Employee> findAll();

    @Select("SELECT " + COLUMNS + " FROM EMPLOYEES WHERE ID = #{id}")
    Employee findById(Long id);

    @Insert("INSERT INTO EMPLOYEES (FIRST_NAME, LAST_NAME, EMAIL, DEPARTMENT, POSITION, SALARY, HIRE_DATE, STATUS, YEARS_OF_SERVICE, PERFORMANCE) "
            + "VALUES (#{firstName}, #{lastName}, #{email}, #{department}, #{position}, #{salary}, #{hireDate}, #{status}, #{yearsOfService}, #{performance})")
    @Options(useGeneratedKeys = true, keyProperty = "id", keyColumn = "ID")
    int insert(Employee employee);

    @Update("UPDATE EMPLOYEES SET FIRST_NAME = #{firstName}, LAST_NAME = #{lastName}, EMAIL = #{email}, DEPARTMENT = #{department}, "
            + "POSITION = #{position}, SALARY = #{salary}, HIRE_DATE = #{hireDate}, STATUS = #{status}, "
            + "YEARS_OF_SERVICE = #{yearsOfService}, PERFORMANCE = #{performance} WHERE ID = #{id}")
    int update(Employee employee);

    @Delete("DELETE FROM EMPLOYEES WHERE ID = #{id}")
    int deleteById(Long id);
}
