package org.wms.chargingsystem.demos.web.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.wms.chargingsystem.demos.web.pojo.Order;
import org.wms.chargingsystem.demos.web.pojo.OrderVO;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Mapper
public interface OrderMapper {
    // 1. 统计总营收
    Double sumTotalRevenue();

    // 2. 插入新订单
    void insertOrder(Order order);

    // 3. 根据流水号查订单
    Order selectByOrderNo(@Param("orderNo") String orderNo);

    // 4. 更新订单状态与金额
    void updateOrder(Order order);

    // 5. 查询我的订单记录
    List<OrderVO> selectMyOrders(@Param("userId") Integer userId);
    Integer countTodayOrders();
    List<Map<String, Object>> getSevenDaysRevenue();
    int autoCloseTimeoutOrders();
    /**
     * ⚡ 大屏专属：拉取全网最新 5 条充电动态 (全量工业字段版)
     */
    /**
     * ⚡ 大屏专属：拉取全网最新 5 条充电动态 (跨表级联，火力全开)
     */
    @Select("SELECT " +
            "o.order_no AS orderNo, " +
            "o.user_id AS userId, " +
            "p.pile_code AS pileCode, " +       // 🚀 连表拿真实的物理设备号
            "o.start_time AS startTime, " +
            "o.end_time AS endTime, " +
            "o.total_fee AS totalMoney, " +
            "ROUND((o.total_fee / p.current_price), 2) AS power, " + // 🚀 核心运算：总价/单价=度数(保留两位小数)
            "o.status " +
            "FROM t_order o " +
            "LEFT JOIN t_pile p ON o.pile_id = p.id " + // 🔗 核心引桥：把订单和电桩连起来
            "ORDER BY o.id DESC LIMIT 5")
    List<Map<String, Object>> getRecentOrders();
}
