package com.demo.sheet.task.enums;

public enum EmployeeSortField {
    ID("id"), EMAIL("email"), ADDRESS("address"), SALARY("salary");
    private final String property;
    EmployeeSortField(String property) { this.property = property; }
    public String property() { return property; }
}
