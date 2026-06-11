package com.inventory.system.service;

import com.inventory.system.vo.DashboardVO;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Map;

public interface StatisticsService {

    DashboardVO getDashboard(Long userId);

    List<Map<String, Object>> getCategoryDistribution(Long userId);

    List<Map<String, Object>> getLocationDistribution(Long userId);

    void exportInventory(Long userId, HttpServletResponse response) throws IOException;

    void exportExpired(Long userId, HttpServletResponse response) throws IOException;
}
