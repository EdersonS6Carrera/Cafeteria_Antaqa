package com.antaqa.cafe.service;

import com.antaqa.cafe.dto.DashboardDto;
import java.util.List;
import java.util.Map;

public interface ReportService {
    DashboardDto getDashboardData();
    List<Map<String, Object>> getSalesReport();
}
