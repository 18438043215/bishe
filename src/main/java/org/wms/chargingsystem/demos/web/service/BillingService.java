package org.wms.chargingsystem.demos.web.service;

import org.springframework.stereotype.Service;
import org.wms.chargingsystem.demos.web.pojo.PriceRule;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
@Service
public class BillingService {

    /**
     * 🚀 核心算法：微积分时间切片计费法
     * * @param startTime 充电开始时间
     * @param endTime   充电结束时间
     * @param totalKwh  总共充了多少度电
     * @param rules     数据库里查出来的计费规则列表
     * @return 最终精确到两位的总账单费用
     */
    public double calculateTotalFee(LocalDateTime startTime, LocalDateTime endTime, double totalKwh, List<PriceRule> rules) {
        // 1. 算出总共充了多少分钟
        long totalMinutes = Duration.between(startTime, endTime).toMinutes();
        if (totalMinutes <= 0) return 0.0;

        // 2. 假设匀速充电，算出每一分钟充了多少度电（切片量）
        double kwhPerMinute = totalKwh / totalMinutes;

        double totalFee = 0.0;

        // 3. 🚀 开启离散时间切片循环
        for (int i = 0; i < totalMinutes; i++) {
            // 获取当前这一分钟的具体时间点
            LocalDateTime currentSlice = startTime.plusMinutes(i);
            LocalTime timeOnly = currentSlice.toLocalTime();

            // 4. 匹配当前分钟属于哪个计费规则
            for (PriceRule rule : rules) {
                // 判断逻辑：当前时间 >= 规则开始时间 且 < 规则结束时间 (左闭右开)
                if (!timeOnly.isBefore(rule.getStartTime()) && timeOnly.isBefore(rule.getEndTime())) {
                    // 找到了！这一分钟的单价 = 基础电费 + 服务费
                    double minutePrice = rule.getElecPrice() + rule.getServicePrice();
                    // 累加这一分钟产生的费用
                    totalFee += kwhPerMinute * minutePrice;
                    break; // 匹配成功，跳出内层循环，进入下一分钟
                }
            }
        }

        // 5. 格式化保留两位小数，返回最终总费用
        return Math.round(totalFee * 100.0) / 100.0;
    }
}
