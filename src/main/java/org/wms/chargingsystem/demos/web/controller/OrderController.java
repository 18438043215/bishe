package org.wms.chargingsystem.demos.web.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.wms.chargingsystem.demos.web.mapper.OrderMapper;
import org.wms.chargingsystem.demos.web.mapper.PileMapper;
import org.wms.chargingsystem.demos.web.mapper.PriceRuleMapper;
import org.wms.chargingsystem.demos.web.pojo.*;
import org.wms.chargingsystem.demos.web.service.OrderService;
import org.wms.chargingsystem.demos.web.service.BillingService;
import org.wms.chargingsystem.demos.web.utils.JwtUtil;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Date;
import java.util.HashMap;

@RestController
@CrossOrigin // 允许小程序跨域请求
public class OrderController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private PileMapper pileMapper;

    @Autowired
    private OrderMapper orderMapper;

    // 🚀 注入刚刚造好的分时计费双引擎
    @Autowired
    private BillingService billingService;

    @Autowired
    private PriceRuleMapper priceRuleMapper;

    /**
     * 🌟 扫码开始充电
     */
    @PostMapping("/orders/start")
    public Result<String> startCharging(
            @RequestHeader("Authorization") String token,
            @RequestBody Map<String, String> params) {

        Integer realUserId = getUserIdFromToken(token);
        if (realUserId == null) return Result.error("登录异常");

        String pileCode = params.get("pileCode");
        Pile pile = pileMapper.selectByPileCode(pileCode);
        if (pile == null) return Result.error("充电桩不存在");
        if (pile.getStatus() != 0) return Result.error("该电桩忙碌中");

        String orderNo = orderService.startCharging(realUserId, pile.getId());
        return Result.success("启动充电成功！订单号：" + orderNo);
    }

    /**
     * 💰 结束充电并结算 (接入分时计费引擎)
     */
    @PostMapping("/orders/stop")
    public Result<String> stopCharging(
            @RequestHeader("Authorization") String token,
            @RequestBody Map<String, String> params) {

        String orderNo = params.get("orderNo");
        Integer realUserId = getUserIdFromToken(token);
        if (realUserId == null) return Result.error("未授权访问");

        // 1. 获取订单基础信息
        Order order = orderMapper.selectByOrderNo(orderNo);
// 🚀 核心修复：如果发现订单早就结束了（状态已经是 2 了）
        if (order != null && order.getStatus() == 2) {
            // 不要报错！直接顺水推舟返回成功，告诉前端“处理完毕，你可以走了”
            return Result.success("订单已在后台结算完成");
        }
        // 2. 转换时间：将老式 Date 转为引擎所需的 LocalDateTime
        LocalDateTime startTime = order.getStartTime().toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
        LocalDateTime endTime = LocalDateTime.now();

        // 3. 计算电量：模拟工业 60kW 直流快充，1分钟充 1度电
        long durationMinutes = Duration.between(startTime, endTime).toMinutes();
        double totalKwh = durationMinutes * 1.0;

        // 4. 🚀 召唤引擎：拉取电网规则，执行“微积分时间切片”计费
        List<PriceRule> rules = priceRuleMapper.getAllRules();
        double finalFee = billingService.calculateTotalFee(startTime, endTime, totalKwh, rules);

        // 5. 执行原有的停止逻辑（如果你的 orderService 没有接收金额的参数，
        // 建议你修改 orderService.stopCharging 让它把 finalFee 保存进数据库）
        String msg = orderService.stopCharging(orderNo, realUserId);

        return Result.success(msg);
    }

    /**
     * 📡 实时对账接口：供小程序每5秒刷新一次 (接入分时计费引擎)
     */
    @GetMapping("/orders/detail")
    public Result<Map<String, Object>> getOrderDetail(
            @RequestHeader("Authorization") String token,
            @RequestParam String orderNo) {

        Order order = orderMapper.selectByOrderNo(orderNo);
        if (order == null) return Result.error("订单不存在");
        if (order == null) return Result.error("订单不存在");

        // 💥 加上这句“照妖镜”代码！！！
        System.out.println("🚨🚨🚨 [DEBUG照妖镜] 前端传来的订单号: " + orderNo);
        System.out.println("🚨🚨🚨 [DEBUG照妖镜] 数据库查到的真实开始时间: " + order.getStartTime());
        // 1. 转换时间
        LocalDateTime startTime = order.getStartTime().toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
        LocalDateTime nowTime = LocalDateTime.now();

        // 2. 计算已充时长和电量
        long durationMinutes = Duration.between(startTime, nowTime).toMinutes();
        double currentTotalKwh = durationMinutes * 1.0;

        // 3. 🚀 召唤引擎：实时运算当前累积的分时账单！
        List<PriceRule> rules = priceRuleMapper.getAllRules();
        double currentTotalFee = billingService.calculateTotalFee(startTime, nowTime, currentTotalKwh, rules);

        // 4. 返回前端实况数据
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("orderNo", orderNo);
        resultMap.put("duration", durationMinutes); // 已充分钟数
        resultMap.put("totalKwh", currentTotalKwh); // 预估已充电量
        resultMap.put("totalFee", String.format("%.2f", currentTotalFee)); // 动态金额
        resultMap.put("status", order.getStatus());

        return Result.success(resultMap);
    }

    /**
     * 📑 我的充电记录
     */
    @GetMapping("/orders/my")
    public Result<List<OrderVO>> getMyOrders(@RequestHeader("Authorization") String token) {
        Integer realUserId = getUserIdFromToken(token);
        if (realUserId == null) return Result.error("未授权访问");
        return Result.success(orderService.getMyOrders(realUserId));
    }

    // 解析 JWT
    private Integer getUserIdFromToken(String token) {
        try {
            Map<String, Object> allClaims = JwtUtil.parseToken(token);
            if (allClaims.get("id") != null) return (Integer) allClaims.get("id");
            if (allClaims.get("claims") != null) {
                Map<String, Object> inner = (Map<String, Object>) allClaims.get("claims");
                return (Integer) inner.get("id");
            }
        } catch (Exception e) { return null; }
        return null;
    }
}
