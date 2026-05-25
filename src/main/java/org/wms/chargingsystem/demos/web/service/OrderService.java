package org.wms.chargingsystem.demos.web.service;

public interface OrderService {
    // 核心业务：车主扫码开始充电
    // 需要传入：谁扫的码(userId)，扫的哪根桩(pileId)
    // 返回：生成好的订单流水号
    String startCharging(Integer userId, Integer pileId);
    // 结束充电，自动扣费

    // 结束充电，自动扣费 (新增 userId 参数用于安全校验)
    String stopCharging(String orderNo, Integer userId);
    // 查询我的账本
    java.util.List<org.wms.chargingsystem.demos.web.pojo.OrderVO> getMyOrders(Integer userId);
}
