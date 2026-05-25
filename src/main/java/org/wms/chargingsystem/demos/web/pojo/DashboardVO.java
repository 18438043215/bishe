package org.wms.chargingsystem.demos.web.pojo;

import java.util.List;
import java.util.Map;

/**
 * 📊 数字化管理大屏 数据传输对象
 */
public class DashboardVO {
    private Integer totalPiles;      // 总充电桩数量
    private Double totalRevenue;     // 平台总营收
    private Integer newUsers;        // 新增/总注册用户数
    private Integer warningCount;    // 设备告警数
    private Integer todayOrders;     // 今日订单总数
    private List<Map<String, Object>> chartData; // 近7天趋势图数据

    // 默认空构造函数
    public DashboardVO() {
    }

    // 全参构造函数 (已更新，包含新增字段)
    public DashboardVO(Integer totalPiles, Double totalRevenue, Integer newUsers,
                       Integer warningCount, Integer todayOrders, List<Map<String, Object>> chartData) {
        this.totalPiles = totalPiles;
        this.totalRevenue = totalRevenue;
        this.newUsers = newUsers;
        this.warningCount = warningCount;
        this.todayOrders = todayOrders;
        this.chartData = chartData;
    }

    // ==========================================
    // 核心 Getter 和 Setter
    // ==========================================

    public Integer getTotalPiles() {
        return totalPiles;
    }

    public void setTotalPiles(Integer totalPiles) {
        this.totalPiles = totalPiles;
    }

    public Double getTotalRevenue() {
        return totalRevenue;
    }

    public void setTotalRevenue(Double totalRevenue) {
        this.totalRevenue = totalRevenue;
    }

    public Integer getNewUsers() {
        return newUsers;
    }

    public void setNewUsers(Integer newUsers) {
        this.newUsers = newUsers;
    }

    public Integer getWarningCount() {
        return warningCount;
    }

    public void setWarningCount(Integer warningCount) {
        this.warningCount = warningCount;
    }

    public Integer getTodayOrders() {
        return todayOrders;
    }

    public void setTodayOrders(Integer todayOrders) {
        this.todayOrders = todayOrders;
    }

    public List<Map<String, Object>> getChartData() {
        return chartData;
    }

    public void setChartData(List<Map<String, Object>> chartData) {
        this.chartData = chartData;
    }

    @Override
    public String toString() {
        return "DashboardVO{" +
                "totalPiles=" + totalPiles +
                ", totalRevenue=" + totalRevenue +
                ", newUsers=" + newUsers +
                ", todayOrders=" + todayOrders +
                ", chartData=" + chartData +
                '}';
    }
}
