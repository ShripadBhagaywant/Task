package com.demo.sheet.task.service;

import com.demo.sheet.task.entity.Employee;
import com.demo.sheet.task.repository.EmployeeRepository;
import com.demo.sheet.task.dto.EmployeeResponse;
import com.demo.sheet.task.enums.EmployeeSortField;
import com.demo.sheet.task.dto.EmployeeSearchRequest;
import com.demo.sheet.task.exception.InvalidRequestException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.io.IOException;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.stream.IntStream;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class EmployeeService {
    private static final int EXPORT_PAGE_SIZE = 1_000;
    private static final int MAX_EXPORT_ROWS = 20_000;

    private final EmployeeRepository repository;
    private final EmployeeSpecificationService specificationService;
    private final EmployeeExcelService excelService;

    @PersistenceContext
    private EntityManager entityManager;

    @Transactional(readOnly = true)
    public Page<EmployeeResponse> find(EmployeeSearchRequest request) {
        validate(request, true);
        int page = request.getPage(), size = request.getSize();
        EmployeeSortField sortBy;
        try {
            sortBy = EmployeeSortField.valueOf(request.getSortBy().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new InvalidRequestException("sortBy must be one of ID, EMAIL, ADDRESS, SALARY");
        }
        var spec = specificationService.build(request);
        return repository.findAll(spec, PageRequest.of(page, size, Sort.by(sortBy.property()).ascending()))
                .map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public void export(EmployeeSearchRequest request, OutputStream output) throws IOException {
        validate(request, false);
        var spec = specificationService.build(request);
        Stream<EmployeeResponse> rows = IntStream.iterate(0, page -> page + 1)
                .mapToObj(page -> loadExportPage(spec, page))
                .takeWhile(page -> !page.isEmpty())
                .flatMap(List::stream)
                .limit(MAX_EXPORT_ROWS);
        excelService.write(rows, output);
    }

    private List<EmployeeResponse> loadExportPage(Specification<Employee> spec, int pageNumber) {
        Page<Employee> page = repository.findAll(spec, PageRequest.of(pageNumber, EXPORT_PAGE_SIZE,
                Sort.by(EmployeeSortField.ID.property()).ascending()));
        List<EmployeeResponse> rows = page.getContent().stream().map(this::toResponse).toList();
        // Detach each batch so the persistence context does not retain all exported entities.
        entityManager.clear();
        return rows;
    }

    private EmployeeResponse toResponse(Employee employee) {
        return EmployeeResponse.builder().id(employee.getId()).firstName(employee.getFirstName())
                .lastName(employee.getLastName()).email(employee.getEmail()).address(employee.getAddress())
                .salary(employee.getSalary()).build();
    }

    private void validate(EmployeeSearchRequest request, boolean pagination) {
        if (request == null) {
            throw new InvalidRequestException("Search parameters are required");
        }
        if (request.getMinSalary() != null && request.getMaxSalary() != null
                && request.getMinSalary().compareTo(request.getMaxSalary()) > 0) {
            throw new InvalidRequestException("minSalary cannot be greater than maxSalary");
        }
        if (pagination && (request.getPage() == null || request.getPage() < 0)) {
            throw new InvalidRequestException("page must be zero or greater");
        }
        if (pagination && (request.getSize() == null || request.getSize() < 1 || request.getSize() > 500)) {
            throw new InvalidRequestException("size must be between 1 and 500");
        }
        if (request.getSortBy() == null || request.getSortBy().isBlank()) {
            throw new InvalidRequestException("sortBy cannot be empty");
        }
    }
}
