package com.demo.sheet.task.dto;

import lombok.Builder;
import lombok.Getter;
import java.math.BigDecimal;

@Getter
@Builder
public class EmployeeResponse {
    private final Long id;
    private final String firstName;
    private final String lastName;
    private final String email;
    private final String address;
    private final BigDecimal salary;
}
