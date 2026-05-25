package org.wms.chargingsystem.demos.web.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.wms.chargingsystem.demos.web.mapper.PileMapper;
import org.wms.chargingsystem.demos.web.mapper.UserMapper;
import org.wms.chargingsystem.demos.web.mapper.OrderMapper;
import org.wms.chargingsystem.demos.web.pojo.Result;
import org.wms.chargingsystem.demos.web.pojo.DashboardVO;
import org.wms.chargingsystem.demos.web.service.OrderService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private PileMapper pileMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private OrderService orderService;

    /**
     * 📊 核心大屏供血接口：集成实时状态 + 历史趋势
     */
    @GetMapping("/dashboard")
    public Result<DashboardVO> getDashboard() {
        DashboardVO vo = new DashboardVO();

        // 🟢 维度 1：总电桩数 (从 PileMapper 获取)
        Integer piles = pileMapper.countAllPiles();
        vo.setTotalPiles(piles != null ? piles : 0);

        // 🟠 维度 2：总用户数 (从 UserMapper 获取)
        Integer users = userMapper.countAllUsers();
        vo.setNewUsers(users != null ? users : 0);

        // 🔵 维度 3：累计总营收 (从 OrderMapper 获取)
        // 注意：这里建议在 VO 里定义为 Double 或 BigDecimal
        Double revenue = orderMapper.sumTotalRevenue();
        vo.setTotalRevenue(revenue != null ? revenue : 0.0);

        // 🔴 维度 4：今日实时订单数 (新增统计)
        Integer todayOrders = orderMapper.countTodayOrders();
        vo.setTodayOrders(todayOrders != null ? todayOrders : 0);

        // 📈 维度 5：近 7 天收益趋势 (专门给 ECharts 折线图供数据)
        // 这里的 List<Map> 会被 Spring 自动转成前端最喜欢的 JSON 数组格式
        List<Map<String, Object>> chartData = orderMapper.getSevenDaysRevenue();
        vo.setChartData(chartData);

        // ⚠️ 维度 6：设备告警数 (预留扩展)
        vo.setWarningCount(0);

        System.out.println("🚀 [Admin] 大屏数字化看板数据组装完毕！数据包：" + vo);
        return Result.success(vo);
    }

    /**
     * 🛡️ 异常干预：管理员强制拔枪结算
     * 场景：用户手机没电了、或是电桩由于硬件原因卡死，管理员后台一键释放。
     */
    @PostMapping("/orders/force-stop")
    public Result<String> forceStopOrder(@RequestParam String orderNo) {
        // 传入 -1 作为管理员标识，绕过 Service 里的“越权检查”
        String msg = orderService.stopCharging(orderNo, -1);
        return Result.success("系统管理员强制干预成功：" + msg);
    }

    // ... 你原有的 getDashboard 等代码 ...

    /**
     * ⚡ 大屏专属：获取实时充电动态流
     */
    @GetMapping("/dashboard/orders")
    public Result<List<Map<String, Object>>> getRecentOrders() {
        List<Map<String, Object>> list = orderMapper.getRecentOrders();
        return Result.success(list);
    }
}
