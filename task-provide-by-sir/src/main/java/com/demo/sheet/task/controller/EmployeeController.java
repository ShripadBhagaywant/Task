package com.demo.sheet.task.controller;

import com.demo.sheet.task.dto.EmployeeResponse;
import com.demo.sheet.task.dto.EmployeeSearchRequest;
import com.demo.sheet.task.service.EmployeeService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;
import java.io.IOException;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/employees")
public class EmployeeController {
    private final EmployeeService service;
    @GetMapping
    public Page<EmployeeResponse> list(@ModelAttribute EmployeeSearchRequest request) {
        return service.find(request);
    }

    @GetMapping("/export")
    public void export(@ModelAttribute EmployeeSearchRequest request,
                       HttpServletResponse response) throws IOException {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=\"employees.xlsx\"");
        response.setHeader("X-Content-Type-Options", "nosniff");
        service.export(request, response.getOutputStream());
    }
}
