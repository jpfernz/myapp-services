package com.workbox.myapp.department.model;

public class DepartmentSummary {

    private String department;
    private Integer totalEmployees;
    private Integer activeEmployees;
    private Double avgSalary;
    private Double avgPerformance;
    private Double avgYearsOfService;

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public Integer getTotalEmployees() {
        return totalEmployees;
    }

    public void setTotalEmployees(Integer totalEmployees) {
        this.totalEmployees = totalEmployees;
    }

    public Integer getActiveEmployees() {
        return activeEmployees;
    }

    public void setActiveEmployees(Integer activeEmployees) {
        this.activeEmployees = activeEmployees;
    }

    public Double getAvgSalary() {
        return avgSalary;
    }

    public void setAvgSalary(Double avgSalary) {
        this.avgSalary = avgSalary;
    }

    public Double getAvgPerformance() {
        return avgPerformance;
    }

    public void setAvgPerformance(Double avgPerformance) {
        this.avgPerformance = avgPerformance;
    }

    public Double getAvgYearsOfService() {
        return avgYearsOfService;
    }

    public void setAvgYearsOfService(Double avgYearsOfService) {
        this.avgYearsOfService = avgYearsOfService;
    }
}
