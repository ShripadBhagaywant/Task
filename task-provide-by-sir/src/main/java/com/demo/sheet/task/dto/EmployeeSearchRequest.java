package com.demo.sheet.task.dto;

import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;

@Getter
@Setter
public class EmployeeSearchRequest {
    private String email;
    private String address;
    private BigDecimal minSalary;
    private BigDecimal maxSalary;
    private Integer page = 0;
    private Integer size = 50;
    private String sortBy = "ID";
}
