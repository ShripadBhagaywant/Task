package com.demo.sheet.task.service;

import com.demo.sheet.task.dto.EmployeeResponse;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.springframework.stereotype.Service;
import java.io.IOException;
import java.io.OutputStream;
import java.util.Iterator;
import java.util.stream.Stream;

@Service
public class EmployeeExcelService {
    public void write(Stream<EmployeeResponse> employees, OutputStream output) throws IOException {
        try (employees; SXSSFWorkbook workbook = new SXSSFWorkbook(200)) {
            workbook.setCompressTempFiles(true);
            var sheet = workbook.createSheet("Employees");
            sheet.createFreezePane(0, 1);
            var header = sheet.createRow(0);
            String[] columns = {"ID", "First name", "Last name", "Email", "Address", "Salary"};
            for (int column = 0; column < columns.length; column++) {
                header.createCell(column).setCellValue(columns[column]);
            }
            Iterator<EmployeeResponse> iterator = employees.iterator();
            int rowNumber = 1;
            while (iterator.hasNext()) {
                EmployeeResponse employee = iterator.next();
                var row = sheet.createRow(rowNumber++);
                row.createCell(0).setCellValue(employee.getId());
                row.createCell(1).setCellValue(employee.getFirstName());
                row.createCell(2).setCellValue(employee.getLastName());
                row.createCell(3).setCellValue(employee.getEmail());
                row.createCell(4).setCellValue(employee.getAddress());
                row.createCell(5).setCellValue(employee.getSalary().doubleValue());
            }
            sheet.setAutoFilter(new org.apache.poi.ss.util.CellRangeAddress(0, rowNumber - 1, 0, columns.length - 1));
            sheet.setColumnWidth(0, 12 * 256);
            sheet.setColumnWidth(1, 20 * 256);
            sheet.setColumnWidth(2, 20 * 256);
            sheet.setColumnWidth(3, 32 * 256);
            sheet.setColumnWidth(4, 36 * 256);
            sheet.setColumnWidth(5, 16 * 256);
            workbook.write(output);
            output.flush();
        }
    }
}
