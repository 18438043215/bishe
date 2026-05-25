package org.wms.chargingsystem.demos.web.service;

import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.wms.chargingsystem.demos.web.mapper.OrderMapper;
import org.wms.chargingsystem.demos.web.mapper.PileMapper;
import org.wms.chargingsystem.demos.web.mapper.PriceRuleMapper;
import org.wms.chargingsystem.demos.web.mapper.UserMapper;
import org.wms.chargingsystem.demos.web.pojo.*;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
public class OrderServiceImpl implements OrderService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private PileMapper pileMapper;

    @Autowired
    private RedissonClient redissonClient;

    // 🚀 注入分时计费引擎与规则字典
    @Autowired
    private BillingService billingService;

    @Autowired
    private PriceRuleMapper priceRuleMapper;

    /**
     * 🚀 扫码启动：分布式锁防超卖版本
     */
    @Override
    public String startCharging(Integer userId, Integer pileId) {
        String lockKey = "lock:pile:id:" + pileId;
        RLock lock = redissonClient.getLock(lockKey);

        try {
            boolean isLocked = lock.tryLock(5, 10, TimeUnit.SECONDS);
            if (!isLocked) {
                throw new RuntimeException("系统繁忙，请稍后再试（锁竞争失败）");
            }
            return executeStartCharging(userId, pileId);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("系统异常，加锁中断");
        } finally {
            if (lock.isLocked() && lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public String executeStartCharging(Integer userId, Integer pileId) {
        Pile pile = pileMapper.selectById(pileId);
        if (pile == null || pile.getStatus() != 0) {
            throw new RuntimeException("该电桩已被占用或不存在！");
        }

        String orderNo = "ORD" + System.currentTimeMillis() + (int)(Math.random() * 900);

        pileMapper.updatePileStatus(pileId, 1);

        Order order = new Order();
        order.setOrderNo(orderNo);
        order.setUserId(userId);
        order.setPileId(pileId);
        order.setStatus(1);
        order.setStartTime(new Date());
        order.setTotalFee(0.0);

        orderMapper.insertOrder(order);
        return orderNo;
    }

    /**
     * 💰 结束充电：核心支付闭环 (已接入微积分分时计费引擎)
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public String stopCharging(String orderNo, Integer userId) {
        // 1. 查找并校验订单
        Order order = orderMapper.selectByOrderNo(orderNo);
        if (order == null || order.getStatus() != 1) {
            return "订单不存在或已结束！";
        }

        Pile pile = pileMapper.selectById(order.getPileId());

        // 2. 核心时间转换
        LocalDateTime startTime = order.getStartTime().toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
        LocalDateTime endTime = LocalDateTime.now();

        // 3. 计算时长与电量 (不满1分钟按1分钟算)
        long durationMinutes = Duration.between(startTime, endTime).toMinutes();
        if (durationMinutes < 1) durationMinutes = 1;
        double totalKwh = durationMinutes * 1.0; // 模拟 60kW 快充，1分钟1度电

        // 4. 🚀 召唤引擎：拉取规则并执行精准计费
        List<PriceRule> rules = priceRuleMapper.getAllRules();
        double feeToPay = billingService.calculateTotalFee(startTime, endTime, totalKwh, rules);

        // 5. 余额校验
        User user = userMapper.selectById(userId);
        if (user.getBalance() < feeToPay) {
            // 事务控制下，这里抛出异常，整个停止充电动作都会撤销，绝不允许欠费逃逸！
            throw new RuntimeException("余额不足！需支付:" + feeToPay + "元，当前余额:" + user.getBalance() + "元");
        }

        // 6. 扣款
        userMapper.updateBalance(userId, user.getBalance() - feeToPay);

        // 7. 更新订单
        // 将 LocalDateTime 转回 Date 以适应老实体的要求
        order.setEndTime(Date.from(endTime.atZone(ZoneId.systemDefault()).toInstant()));
        order.setTotalFee(feeToPay);
        order.setStatus(2); // 2: 已完成
        orderMapper.updateOrder(order);

        // 8. 释放电桩
        pileMapper.updatePileStatus(pile.getId(), 0);

        return "结算成功！本次充电 " + durationMinutes + " 分钟，精准扣费: " + feeToPay + " 元。";
    }

    @Override
    public List<OrderVO> getMyOrders(Integer userId) {
        return orderMapper.selectMyOrders(userId);
    }
}
