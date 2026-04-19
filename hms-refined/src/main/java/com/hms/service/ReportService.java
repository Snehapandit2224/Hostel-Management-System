package com.hms.service;

import com.hms.entity.Report;
import java.util.Map;

public interface ReportService {
    Map<String, Object> generateOccupancyReport(String username);
    Map<String, Object> generateFeeReport(String username, String period);
    Map<String, Object> generateComplaintReport(String username);
    Map<String, Object> generateMaintenanceReport(String username);
}
