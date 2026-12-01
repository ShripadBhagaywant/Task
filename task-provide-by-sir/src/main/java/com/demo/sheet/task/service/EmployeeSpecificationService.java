package com.demo.sheet.task.service;

import com.demo.sheet.task.dto.EmployeeSearchRequest;
import com.demo.sheet.task.entity.Employee;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

@Service
public class EmployeeSpecificationService {
    public Specification<Employee> build(EmployeeSearchRequest request) {
        Specification<Employee> spec = (root, query, cb) -> cb.conjunction();
        if (request.getEmail() != null && !request.getEmail().isBlank())
            spec = spec.and((r,q,cb) -> cb.equal(r.get("email"), request.getEmail()));
        if (request.getAddress() != null && !request.getAddress().isBlank())
            spec = spec.and((r,q,cb) -> cb.equal(r.get("address"), request.getAddress()));
        if (request.getMinSalary() != null)
            spec = spec.and((r,q,cb) -> cb.greaterThanOrEqualTo(r.get("salary"), request.getMinSalary()));
        if (request.getMaxSalary() != null)
            spec = spec.and((r,q,cb) -> cb.lessThanOrEqualTo(r.get("salary"), request.getMaxSalary()));
        return spec;
    }
}
