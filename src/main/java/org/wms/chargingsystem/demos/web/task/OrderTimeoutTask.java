package org.wms.chargingsystem.demos.web.task;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.wms.chargingsystem.demos.web.mapper.OrderMapper;

@Component
public class OrderTimeoutTask {

    @Autowired
    private OrderMapper orderMapper;

    // 🚀 fixedRate = 60000 表示每隔 60 秒（1分钟）执行一次巡检
    @Scheduled(fixedRate = 60000)
    public void checkTimeoutOrders() {
        System.out.println("🕵️‍♂️ [系统巡检] 正在扫描异常霸占电桩的超时订单...");

        try {
            int updatedCount = orderMapper.autoCloseTimeoutOrders();
            if (updatedCount > 0) {
                System.out.println("🚨 [警报解除] 发现并强制关闭了 " + updatedCount + " 个超时订单，电桩已重新释放入网！");
            }
        } catch (Exception e) {
            System.err.println("❌ 巡检任务执行异常：" + e.getMessage());
        }
    }
}
