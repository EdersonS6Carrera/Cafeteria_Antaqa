package com.antaqa.cafe.controller;

import com.antaqa.cafe.dto.DashboardDto;
import com.antaqa.cafe.service.ReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reports")
@PreAuthorize("hasRole('ADMINISTRADOR')")
public class ReportController {

    @Autowired
    private ReportService reportService;

    @GetMapping("/dashboard")
    public ResponseEntity<DashboardDto> getDashboard() {
        return ResponseEntity.ok(reportService.getDashboardData());
    }

    @GetMapping("/sales")
    public ResponseEntity<List<Map<String, Object>>> getSalesReport() {
        return ResponseEntity.ok(reportService.getSalesReport());
    }
}
